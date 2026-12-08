package com.pipeline.api.alert.ingestion

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class AlertEvent(
    @field:Min(1)
    val schemaVersion: Int,
    val eventId: UUID,
    @field:Size(min = 1, max = 255)
    val transactionReference: String,
    @field:Size(min = 1, max = 64)
    val cardId: String,
    @field:DecimalMin("0.0")
    @field:DecimalMax("1.0")
    val riskScore: Double,
    @field:Pattern(regexp = "^[A-Z][A-Z0-9_]{0,63}$")
    val ruleId: String,
    val eventTime: Instant,
)
