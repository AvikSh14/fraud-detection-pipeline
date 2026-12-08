package com.pipeline.api.alert.repository

import com.pipeline.api.alert.domain.Alert
import com.pipeline.api.alert.domain.AlertStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface AlertRepository : JpaRepository<Alert, UUID> {
    fun findByStatus(status: AlertStatus, pageable: Pageable): Page<Alert>

    @Modifying
    @Query(
        value = """
            INSERT INTO alerts (id, transaction_reference, risk_score, card_id, rule_id, event_time,
                                status, created_at, updated_at, version)
            VALUES (:id, :transactionReference, :riskScore, :cardId, :ruleId, :eventTime,
                    'NEW', :receivedAt, :receivedAt, 0)
            ON CONFLICT (id) DO NOTHING
        """,
        nativeQuery = true,
    )
    fun insertIfAbsent(
        @Param("id") id: UUID,
        @Param("transactionReference") transactionReference: String,
        @Param("riskScore") riskScore: Double,
        @Param("cardId") cardId: String,
        @Param("ruleId") ruleId: String,
        @Param("eventTime") eventTime: Instant,
        @Param("receivedAt") receivedAt: Instant,
    ): Int
}
