package com.pipeline.api.alert.ingestion

import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SchemaRegistryConfig
import com.networknt.schema.SpecificationVersion
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.node.ObjectNode
import tools.jackson.module.kotlin.jacksonMapperBuilder
import tools.jackson.module.kotlin.readValue
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlin.test.Test

class AlertEventContractTest {

    private val contractsDirectory = File(System.getProperty("alertContractsDirectory"))
    private val strictJsonMapper = jacksonMapperBuilder()
        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .build()
    private val alertEventSchema = SchemaRegistry
        .withDefaultDialect(SpecificationVersion.DRAFT_2020_12) { registryBuilder ->
            registryBuilder.schemaRegistryConfig(
                SchemaRegistryConfig.builder().formatAssertionsEnabled(true).build()
            )
        }
        .getSchema(contractsDirectory.resolve("alert-event.schema.json").readText())

    private val expectedAlertEvent = AlertEvent(
        schemaVersion = 1,
        eventId = UUID.fromString("6f1c2a8e-4b7d-4e2a-9c3f-1d5e8a7b9c01"),
        transactionReference = "3b9e7f42-8c1d-4a6e-b2f5-9d0c7e1a4b38",
        cardId = "card-0007",
        riskScore = 0.92,
        ruleId = "HIGH_AMOUNT",
        eventTime = Instant.parse("2026-11-27T10:15:30.123Z"),
    )

    @ParameterizedTest
    @ValueSource(strings = [CURRENT_SAMPLE, FUTURE_VERSION_SAMPLE])
    fun `sample event matches the schema`(sampleFileName: String) {
        assertThat(alertEventSchema.validate(readSample(sampleFileName))).isEmpty()
    }

    @Test
    fun `current sample deserializes into AlertEvent`() {
        val alertEvent = strictJsonMapper.readValue<AlertEvent>(sampleText(CURRENT_SAMPLE))

        assertThat(alertEvent).isEqualTo(expectedAlertEvent)
    }

    @Test
    fun `future version sample deserializes and its unknown field is ignored`() {
        val alertEvent = strictJsonMapper.readValue<AlertEvent>(sampleText(FUTURE_VERSION_SAMPLE))

        assertThat(alertEvent).isEqualTo(expectedAlertEvent.copy(schemaVersion = 2))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            """{"riskScore": 1.5}""",
            """{"eventId": "not-a-uuid"}""",
            """{"eventTime": "27.11.2026 10:15"}""",
            """{"ruleId": "high_amount"}""",
            """{"schemaVersion": 0}""",
        ]
    )
    fun `schema rejects an event with an invalid field`(invalidField: String) {
        val invalidEvent = currentSampleWith(strictJsonMapper.readTree(invalidField) as ObjectNode)

        assertThat(alertEventSchema.validate(invalidEvent)).isNotEmpty()
    }

    @ParameterizedTest
    @ValueSource(strings = ["schemaVersion", "eventId", "transactionReference", "cardId", "riskScore", "ruleId", "eventTime"])
    fun `schema rejects an event with a missing field`(missingField: String) {
        val invalidEvent = readSample(CURRENT_SAMPLE).apply { remove(missingField) }

        assertThat(alertEventSchema.validate(invalidEvent)).isNotEmpty()
    }

    private fun sampleText(sampleFileName: String): String = contractsDirectory.resolve(sampleFileName).readText()

    private fun readSample(sampleFileName: String): ObjectNode = strictJsonMapper.readTree(sampleText(sampleFileName)) as ObjectNode

    private fun currentSampleWith(overrides: ObjectNode): ObjectNode =
        readSample(CURRENT_SAMPLE).setAll(overrides)

    companion object {
        private const val CURRENT_SAMPLE = "alert-event.v1.json"
        private const val FUTURE_VERSION_SAMPLE = "alert-event.future-version.json"
    }
}
