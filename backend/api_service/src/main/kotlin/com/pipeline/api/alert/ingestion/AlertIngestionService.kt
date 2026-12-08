package com.pipeline.api.alert.ingestion

import com.pipeline.api.alert.repository.AlertRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.time.temporal.ChronoUnit

enum class IngestionOutcome { STORED, DUPLICATE }

@Service
class AlertIngestionService(
    private val alertRepository: AlertRepository,
    private val clock: Clock,
) {

    @Transactional
    fun ingest(alertEvent: AlertEvent): IngestionOutcome {
        val insertedRows = alertRepository.insertIfAbsent(
            id = alertEvent.eventId,
            transactionReference = alertEvent.transactionReference,
            riskScore = alertEvent.riskScore,
            cardId = alertEvent.cardId,
            ruleId = alertEvent.ruleId,
            eventTime = alertEvent.eventTime,
            receivedAt = Instant.now(clock).truncatedTo(ChronoUnit.MICROS),
        )
        return if (insertedRows == 1) IngestionOutcome.STORED else IngestionOutcome.DUPLICATE
    }
}
