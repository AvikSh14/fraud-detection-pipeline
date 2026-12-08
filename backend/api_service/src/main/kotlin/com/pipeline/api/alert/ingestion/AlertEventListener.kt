package com.pipeline.api.alert.ingestion

import com.pipeline.api.alert.metrics.AlertIngestionMetrics
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class AlertEventListener(
    private val alertEventParser: AlertEventParser,
    private val alertIngestionService: AlertIngestionService,
    private val alertIngestionMetrics: AlertIngestionMetrics,
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        id = "alert-ingestion",
        groupId = "\${spring.kafka.consumer.group-id}",
        clientIdPrefix = "alert-ingestion",
        topics = ["\${alert-ingestion.topic}"],
    )
    fun onAlertEvent(record: ConsumerRecord<String?, String?>) {
        val alertEvent = alertEventParser.parse(record.value())
        when (alertIngestionService.ingest(alertEvent)) {
            IngestionOutcome.STORED -> {
                alertIngestionMetrics.recordStored()
                logger.info(
                    "Stored alert {} from partition {} offset {}",
                    alertEvent.eventId, record.partition(), record.offset(),
                )
            }
            IngestionOutcome.DUPLICATE -> {
                alertIngestionMetrics.recordDuplicate()
                logger.info(
                    "Skipped duplicate alert {} from partition {} offset {}",
                    alertEvent.eventId, record.partition(), record.offset(),
                )
            }
        }
    }
}
