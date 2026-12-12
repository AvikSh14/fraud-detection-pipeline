package com.pipeline.generator.model

object TransactionTestData {

    fun newTransaction(
        cardId: String = "card-0007",
        amountCents: Long = 4250,
    ) = Transaction(
        schemaVersion = Transaction.SCHEMA_VERSION,
        transactionId = "3b9e7f42-8c1d-4a6e-b2f5-9d0c7e1a4b38",
        cardId = cardId,
        merchant = "Coffee Shop",
        merchantCountry = "DE",
        amountCents = amountCents,
        currency = "EUR",
        timestamp = 1_795_774_530_123,
    )
}
