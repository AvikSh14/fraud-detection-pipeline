package com.pipeline.processor.alert

import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SchemaRegistryConfig
import com.networknt.schema.SpecificationVersion
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.JsonNode
import tools.jackson.module.kotlin.jacksonMapperBuilder
import tools.jackson.module.kotlin.readValue
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AlertEventContractTest {

    private val contractsDirectory = File(System.getProperty("alertContractsDirectory"))
    private val jsonMapper = jacksonMapperBuilder().build()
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

    @Test
    fun `serialized alert event matches the schema`() {
        val serializedEvent = jsonMapper.valueToTree<JsonNode>(expectedAlertEvent)

        val schemaErrors = alertEventSchema.validate(serializedEvent)

        assertTrue(schemaErrors.isEmpty(), "schema errors: $schemaErrors")
    }

    @Test
    fun `serialized alert event equals the current sample`() {
        val serializedEvent = jsonMapper.readTree(jsonMapper.writeValueAsString(expectedAlertEvent))

        assertEquals(jsonMapper.readTree(sampleText(CURRENT_SAMPLE)), serializedEvent)
    }

    @Test
    fun `current sample deserializes into AlertEvent`() {
        assertEquals(expectedAlertEvent, strictJsonMapper.readValue<AlertEvent>(sampleText(CURRENT_SAMPLE)))
    }

    @Test
    fun `future version sample deserializes and its unknown field is ignored`() {
        assertEquals(
            expectedAlertEvent.copy(schemaVersion = 2),
            strictJsonMapper.readValue<AlertEvent>(sampleText(FUTURE_VERSION_SAMPLE)),
        )
    }

    private fun sampleText(sampleFileName: String): String = contractsDirectory.resolve(sampleFileName).readText()

    companion object {
        private const val CURRENT_SAMPLE = "alert-event.v1.json"
        private const val FUTURE_VERSION_SAMPLE = "alert-event.future-version.json"
    }
}
