package com.pipeline.api.alert.ingestion

import jakarta.validation.Validation
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource
import tools.jackson.core.JacksonException
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.util.UUID
import kotlin.test.Test

class AlertEventParserTest {

    private val alertEventParser = AlertEventParser(
        jsonMapper = jacksonMapperBuilder().build(),
        validator = Validation.buildDefaultValidatorFactory().validator,
    )

    @Test
    fun `parses a valid event`() {
        val alertEvent = alertEventParser.parse(alertEventJson())

        assertThat(alertEvent.eventId).isEqualTo(UUID.fromString(EVENT_ID))
        assertThat(alertEvent.riskScore).isEqualTo(0.92)
        assertThat(alertEvent.ruleId).isEqualTo("HIGH_AMOUNT")
    }

    @Test
    fun `ignores fields it does not know`() {
        val alertEvent = alertEventParser.parse(alertEventJson(extraField = """"merchantCountry": "DE","""))

        assertThat(alertEvent.eventId).isEqualTo(UUID.fromString(EVENT_ID))
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = ["   "])
    fun `rejects an empty message`(message: String?) {
        assertThatThrownBy { alertEventParser.parse(message) }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("empty")
    }

    @Test
    fun `rejects a JSON null message`() {
        assertThatThrownBy { alertEventParser.parse("null") }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("JSON null")
    }

    @ParameterizedTest
    @ValueSource(strings = ["{not json", "[]", """{"schemaVersion": 1}"""])
    fun `rejects a message that is not an alert event`(message: String) {
        assertThatThrownBy { alertEventParser.parse(message) }
            .isInstanceOf(JacksonException::class.java)
    }

    @Test
    fun `rejects a risk score above 1`() {
        assertThatThrownBy { alertEventParser.parse(alertEventJson(riskScore = "1.5")) }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("riskScore")
    }

    @Test
    fun `rejects a rule id that breaks the pattern`() {
        assertThatThrownBy { alertEventParser.parse(alertEventJson(ruleId = "high_amount")) }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("ruleId")
    }

    @Test
    fun `rejects schema version 0`() {
        assertThatThrownBy { alertEventParser.parse(alertEventJson(schemaVersion = 0)) }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("schemaVersion")
    }

    @Test
    fun `rejects an empty card id`() {
        assertThatThrownBy { alertEventParser.parse(alertEventJson(cardId = "")) }
            .isInstanceOf(InvalidAlertEventException::class.java)
            .hasMessageContaining("cardId")
    }

    private fun alertEventJson(
        schemaVersion: Int = 1,
        cardId: String = "card-0007",
        riskScore: String = "0.92",
        ruleId: String = "HIGH_AMOUNT",
        extraField: String = "",
    ) = """
        {
          $extraField
          "schemaVersion": $schemaVersion,
          "eventId": "$EVENT_ID",
          "transactionReference": "3b9e7f42-8c1d-4a6e-b2f5-9d0c7e1a4b38",
          "cardId": "$cardId",
          "riskScore": $riskScore,
          "ruleId": "$ruleId",
          "eventTime": "2026-11-27T10:15:30.123Z"
        }
    """.trimIndent()

    companion object {
        private const val EVENT_ID = "6f1c2a8e-4b7d-4e2a-9c3f-1d5e8a7b9c01"
    }
}
