package com.pipeline.generator.model

import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val schemaVersion: Int,
    val transactionId: String,
    val cardId: String,
    val merchant: String,
    val merchantCountry: String,
    val amountCents: Long,
    val currency: String,
    val timestamp: Long,
) {
    companion object {
        const val SCHEMA_VERSION = 1
    }
}
