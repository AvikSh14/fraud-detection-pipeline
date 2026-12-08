package com.pipeline.api.alert.ingestion

import com.pipeline.api.alert.metrics.AlertIngestionMetrics
import org.apache.kafka.common.TopicPartition
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries
import tools.jackson.core.JacksonException

@Configuration(proxyBeanMethods = false)
class AlertIngestionErrorHandlingConfiguration {

    private val logger = LoggerFactory.getLogger(javaClass)

    @Bean
    fun alertIngestionErrorHandler(
        kafkaTemplate: KafkaTemplate<*, *>,
        alertIngestionProperties: AlertIngestionProperties,
        alertIngestionMetrics: AlertIngestionMetrics,
    ): DefaultErrorHandler {
        val deadLetterPublisher = DeadLetterPublishingRecoverer(kafkaTemplate) { record, _ ->
            TopicPartition(alertIngestionProperties.deadLetterTopic, record.partition())
        }
        val backOff = ExponentialBackOffWithMaxRetries(MAX_RETRIES).apply {
            initialInterval = INITIAL_RETRY_INTERVAL_MILLIS
            multiplier = RETRY_MULTIPLIER
            maxInterval = MAX_RETRY_INTERVAL_MILLIS
        }
        return DefaultErrorHandler({ record, exception ->
            deadLetterPublisher.accept(record, exception)
            alertIngestionMetrics.recordDeadLettered()
            logger.warn(
                "Sent record from partition {} offset {} to {}: {}",
                record.partition(), record.offset(), alertIngestionProperties.deadLetterTopic,
                exception.cause?.message ?: exception.message,
            )
        }, backOff).apply {
            addNotRetryableExceptions(JacksonException::class.java, InvalidAlertEventException::class.java)
        }
    }

    companion object {
        private const val MAX_RETRIES = 4
        private const val INITIAL_RETRY_INTERVAL_MILLIS = 500L
        private const val RETRY_MULTIPLIER = 2.0
        private const val MAX_RETRY_INTERVAL_MILLIS = 5_000L
    }
}
