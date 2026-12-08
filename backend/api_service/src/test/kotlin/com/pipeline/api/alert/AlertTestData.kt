package com.pipeline.api.alert

import com.pipeline.api.alert.domain.Alert
import com.pipeline.api.alert.domain.AlertStatus
import com.pipeline.api.alert.domain.AlertStatusHistory
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

// Postgres TIMESTAMPTZ keeps microseconds; truncating keeps values equal after a round trip
fun nowInMicros(): Instant = Instant.now().truncatedTo(ChronoUnit.MICROS)

fun newAlert(status: AlertStatus = AlertStatus.NEW, id: UUID = UUID.randomUUID()): Alert {
    val now = nowInMicros()
    return Alert(
        id = id,
        transactionReference = "txn-ref",
        riskScore = 0.56,
        cardId = "card-0042",
        ruleId = "HIGH_AMOUNT",
        eventTime = now.minusSeconds(5),
        status = status,
        createdAt = now,
        updatedAt = now
    )
}

fun newStatusChange(
    alert: Alert,
    previousStatus: AlertStatus,
    newStatus: AlertStatus,
    changedAt: Instant = nowInMicros(),
    id: UUID = UUID.randomUUID(),
) = AlertStatusHistory(
    id = id,
    alert = alert,
    previousStatus = previousStatus,
    newStatus = newStatus,
    changedBy = "analyst@example.com",
    changedAt = changedAt
)
