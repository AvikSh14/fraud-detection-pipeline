package com.pipeline.api.alert.ingestion

import jakarta.validation.Validator
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

class InvalidAlertEventException(message: String) : RuntimeException(message)

@Component
class AlertEventParser(
    private val jsonMapper: JsonMapper,
    private val validator: Validator,
) {

    fun parse(message: String?): AlertEvent {
        if (message.isNullOrBlank()) {
            throw InvalidAlertEventException("Alert event message is empty")
        }
        val alertEvent: AlertEvent = jsonMapper.readValue(message, AlertEvent::class.java)
            ?: throw InvalidAlertEventException("Alert event message is JSON null")
        val violations = validator.validate(alertEvent)
        if (violations.isNotEmpty()) {
            val details = violations
                .map { violation -> "${violation.propertyPath} ${violation.message}" }
                .sorted()
                .joinToString("; ")
            throw InvalidAlertEventException("Alert event ${alertEvent.eventId} breaks the contract: $details")
        }
        return alertEvent
    }
}
