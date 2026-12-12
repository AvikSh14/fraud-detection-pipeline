package com.pipeline.generator.model

import com.pipeline.generator.generator.TransactionGenerator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionTest {

    @Test
    fun `generator produces values within the configured ranges`() {
        repeat(1_000) {
            val transaction = TransactionGenerator.random(now = 1_700_000_000_000)

            assertTrue(transaction.amountCents in 100 until 20_000, "amount out of range: ${transaction.amountCents}")
            assertTrue(transaction.cardId.startsWith("card-"), "unexpected cardId: ${transaction.cardId}")
            assertEquals(1_700_000_000_000, transaction.timestamp)
        }
    }
}
