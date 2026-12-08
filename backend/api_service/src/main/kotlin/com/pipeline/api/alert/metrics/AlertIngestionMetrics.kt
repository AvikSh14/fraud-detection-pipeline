package com.pipeline.api.alert.metrics

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component

@Component
class AlertIngestionMetrics(meterRegistry: MeterRegistry) {

    private val storedCounter = outcomeCounter(meterRegistry, OUTCOME_STORED)
    private val duplicateCounter = outcomeCounter(meterRegistry, OUTCOME_DUPLICATE)
    private val deadLetteredCounter = outcomeCounter(meterRegistry, OUTCOME_DEAD_LETTERED)

    fun recordStored() = storedCounter.increment()

    fun recordDuplicate() = duplicateCounter.increment()

    fun recordDeadLettered() = deadLetteredCounter.increment()

    private fun outcomeCounter(meterRegistry: MeterRegistry, outcome: String): Counter =
        Counter.builder(INGESTED_COUNTER)
            .description("Alert events read from Kafka, by outcome")
            .tag("outcome", outcome)
            .register(meterRegistry)

    companion object {
        const val INGESTED_COUNTER = "alerts.ingested"
        const val OUTCOME_STORED = "stored"
        const val OUTCOME_DUPLICATE = "duplicate"
        const val OUTCOME_DEAD_LETTERED = "dead_lettered"
    }
}
