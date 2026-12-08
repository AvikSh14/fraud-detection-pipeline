package com.pipeline.api.alert.ingestion

import com.pipeline.api.KafkaContainerConfiguration
import com.pipeline.api.TestcontainersConfiguration
import com.pipeline.api.alert.domain.AlertStatus
import com.pipeline.api.alert.metrics.AlertIngestionMetrics
import com.pipeline.api.alert.repository.AlertRepository
import io.micrometer.core.instrument.MeterRegistry
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.KafkaHeaders
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.test.Test

@SpringBootTest
@Import(TestcontainersConfiguration::class, KafkaContainerConfiguration::class)
class AlertIngestionIntegrationTest {

    @Autowired
    lateinit var kafkaTemplate: KafkaTemplate<String, String>
    @Autowired
    lateinit var consumerFactory: ConsumerFactory<String, String>
    @Autowired
    lateinit var alertIngestionProperties: AlertIngestionProperties
    @Autowired
    lateinit var alertRepository: AlertRepository
    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate
    @Autowired
    lateinit var meterRegistry: MeterRegistry

    @Test
    fun `a valid alert event is stored as a new alert`() {
        val eventId = UUID.randomUUID()

        send(CARD_ID, alertEventJson(eventId))

        await().atMost(WAIT_LIMIT).untilAsserted {
            val storedAlert = alertRepository.findById(eventId).orElseThrow()
            assertThat(storedAlert.status).isEqualTo(AlertStatus.NEW)
            assertThat(storedAlert.cardId).isEqualTo(CARD_ID)
            assertThat(storedAlert.ruleId).isEqualTo("HIGH_AMOUNT")
            assertThat(storedAlert.riskScore).isEqualTo(0.92)
            assertThat(storedAlert.eventTime).isEqualTo(Instant.parse(EVENT_TIME))
        }
    }

    @Test
    fun `the same event delivered twice creates exactly one row`() {
        val eventId = UUID.randomUUID()
        val duplicatesBefore = ingestedCount(AlertIngestionMetrics.OUTCOME_DUPLICATE)

        send(CARD_ID, alertEventJson(eventId))
        send(CARD_ID, alertEventJson(eventId))

        await().atMost(WAIT_LIMIT).untilAsserted {
            assertThat(ingestedCount(AlertIngestionMetrics.OUTCOME_DUPLICATE)).isEqualTo(duplicatesBefore + 1)
        }
        assertThat(rowCount(eventId)).isEqualTo(1)
    }

    @Test
    fun `a malformed message goes to the dead letter topic and the next message on the partition is still processed`() {
        val malformedMessage = "{not json ${UUID.randomUUID()}"
        val nextEventId = UUID.randomUUID()

        send(CARD_ID, malformedMessage)
        send(CARD_ID, alertEventJson(nextEventId))

        val deadLetter = awaitDeadLetter(malformedMessage)
        assertThat(deadLetter.key()).isEqualTo(CARD_ID)
        assertThat(headerValue(deadLetter, KafkaHeaders.DLT_ORIGINAL_TOPIC)).isEqualTo(alertIngestionProperties.topic)
        await().atMost(WAIT_LIMIT).untilAsserted {
            assertThat(alertRepository.findById(nextEventId)).isPresent
        }
    }

    @Test
    fun `an event that breaks the contract is dead lettered after one attempt and not stored`() {
        val eventId = UUID.randomUUID()
        val contractBreakingMessage = alertEventJson(eventId, riskScore = "1.5")
        val deadLetteredBefore = ingestedCount(AlertIngestionMetrics.OUTCOME_DEAD_LETTERED)
        val failedAttemptsBefore = failedListenerCalls(InvalidAlertEventException::class.java.simpleName)

        send(CARD_ID, contractBreakingMessage)

        val deadLetter = awaitDeadLetter(contractBreakingMessage)
        assertThat(headerValue(deadLetter, KafkaHeaders.DLT_EXCEPTION_CAUSE_FQCN))
            .isEqualTo(InvalidAlertEventException::class.java.name)
        await().atMost(WAIT_LIMIT).untilAsserted {
            assertThat(ingestedCount(AlertIngestionMetrics.OUTCOME_DEAD_LETTERED)).isGreaterThan(deadLetteredBefore)
        }
        assertThat(failedListenerCalls(InvalidAlertEventException::class.java.simpleName))
            .isEqualTo(failedAttemptsBefore + 1)
        assertThat(rowCount(eventId)).isZero()
    }

    private fun send(key: String, message: String) {
        kafkaTemplate.send(alertIngestionProperties.topic, key, message).get()
    }

    private fun awaitDeadLetter(message: String): ConsumerRecord<String, String> {
        consumerFactory.createConsumer("dead-letter-reader-${UUID.randomUUID()}", null).use { consumer ->
            consumer.subscribe(listOf(alertIngestionProperties.deadLetterTopic))
            var deadLetter: ConsumerRecord<String, String>? = null
            await().atMost(WAIT_LIMIT).until {
                deadLetter = consumer.poll(POLL_TIMEOUT).firstOrNull { record -> record.value() == message }
                deadLetter != null
            }
            return deadLetter!!
        }
    }

    private fun headerValue(record: ConsumerRecord<String, String>, headerName: String): String? =
        record.headers().lastHeader(headerName)?.value()?.toString(Charsets.UTF_8)

    private fun ingestedCount(outcome: String): Double =
        meterRegistry.get(AlertIngestionMetrics.INGESTED_COUNTER).tag("outcome", outcome).counter().count()

    private fun failedListenerCalls(exceptionName: String): Long =
        meterRegistry.find(LISTENER_TIMER)
            .tags("result", "failure", "exception", exceptionName)
            .timers()
            .sumOf { timer -> timer.count() }

    private fun rowCount(alertId: UUID): Int =
        jdbcTemplate.queryForObject("SELECT count(*) FROM alerts WHERE id = ?", Int::class.java, alertId)!!

    private fun alertEventJson(eventId: UUID, riskScore: String = "0.92") = """
        {
          "schemaVersion": 1,
          "eventId": "$eventId",
          "transactionReference": "txn-$eventId",
          "cardId": "$CARD_ID",
          "riskScore": $riskScore,
          "ruleId": "HIGH_AMOUNT",
          "eventTime": "$EVENT_TIME"
        }
    """.trimIndent()

    companion object {
        private const val CARD_ID = "card-0099"
        private const val LISTENER_TIMER = "spring.kafka.listener"
        private const val EVENT_TIME = "2026-12-08T09:30:00.123456Z"
        private val WAIT_LIMIT = Duration.ofSeconds(30)
        private val POLL_TIMEOUT = Duration.ofMillis(500)
    }
}
