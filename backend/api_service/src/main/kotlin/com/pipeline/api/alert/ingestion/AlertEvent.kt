package com.pipeline.api.alert.ingestion

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.time.Instant
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class AlertEvent(
    val schemaVersion: Int,
    val eventId: UUID,
    val transactionReference: String,
    val cardId: String,
    val riskScore: Double,
    val ruleId: String,
    val eventTime: Instant,
)
