package com.pipeline.generator.model

import com.networknt.schema.InputFormat
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SchemaRegistryConfig
import com.networknt.schema.SpecificationVersion
import com.pipeline.generator.generator.TransactionGenerator
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionContractTest {

    private val contractsDirectory = File(System.getProperty("transactionContractsDirectory"))
    private val transactionSchema = SchemaRegistry
        .withDefaultDialect(SpecificationVersion.DRAFT_2020_12) { registryBuilder ->
            registryBuilder.schemaRegistryConfig(
                SchemaRegistryConfig.builder().formatAssertionsEnabled(true).build()
            )
        }
        .getSchema(contractsDirectory.resolve("transaction.schema.json").readText())

    @Test
    fun `serialized transaction matches the schema`() {
        assertMatchesSchema(Json.encodeToString(TransactionTestData.newTransaction()))
    }

    @Test
    fun `serialized transaction equals the current sample`() {
        val serializedTransaction = Json.parseToJsonElement(Json.encodeToString(TransactionTestData.newTransaction()))

        assertEquals(Json.parseToJsonElement(sampleText(CURRENT_SAMPLE)), serializedTransaction)
    }

    @Test
    fun `generated transactions match the schema`() {
        repeat(100) {
            assertMatchesSchema(Json.encodeToString(TransactionGenerator.random()))
        }
    }

    @Test
    fun `future version sample is still valid against the schema`() {
        assertMatchesSchema(sampleText(FUTURE_VERSION_SAMPLE))
    }

    private fun assertMatchesSchema(transactionJson: String) {
        val schemaErrors = transactionSchema.validate(transactionJson, InputFormat.JSON)

        assertTrue(schemaErrors.isEmpty(), "schema errors: $schemaErrors in $transactionJson")
    }

    private fun sampleText(sampleFileName: String): String = contractsDirectory.resolve(sampleFileName).readText()

    companion object {
        private const val CURRENT_SAMPLE = "transaction.v1.json"
        private const val FUTURE_VERSION_SAMPLE = "transaction.future-version.json"
    }
}
