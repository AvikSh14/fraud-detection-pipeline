package com.pipeline.api.alert.ingestion

import com.pipeline.api.alert.metrics.AlertIngestionMetrics
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.TopicPartition
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.listener.RetryListener
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries
import tools.jackson.core.JacksonException

@Configuration(proxyBeanMethods = false)
class AlertIngestionErrorHandlingConfiguration {

    @Bean
    fun alertIngestionErrorHandler(
        kafkaTemplate: KafkaTemplate<*, *>,
        alertIngestionProperties: AlertIngestionProperties,
        alertIngestionMetrics: AlertIngestionMetrics,
    ): DefaultErrorHandler {
        val deadLetterPublisher = DeadLetterPublishingRecoverer(kafkaTemplate) { _, _ ->
            TopicPartition(alertIngestionProperties.deadLetterTopic, PARTITION_CHOSEN_BY_KEY)
        }
        val backOff = ExponentialBackOffWithMaxRetries(MAX_RETRIES).apply {
            initialInterval = INITIAL_RETRY_INTERVAL_MILLIS
            multiplier = RETRY_MULTIPLIER
            maxInterval = MAX_RETRY_INTERVAL_MILLIS
        }
        return DefaultErrorHandler(deadLetterPublisher, backOff).apply {
            addNotRetryableExceptions(JacksonException::class.java, InvalidAlertEventException::class.java)
            setRetryListeners(
                DeadLetterMetricsListener(alertIngestionMetrics, alertIngestionProperties.deadLetterTopic)
            )
        }
    }

    private class DeadLetterMetricsListener(
        private val alertIngestionMetrics: AlertIngestionMetrics,
        private val deadLetterTopic: String,
    ) : RetryListener {

        private val logger = LoggerFactory.getLogger(AlertIngestionErrorHandlingConfiguration::class.java)

        override fun failedDelivery(record: ConsumerRecord<*, *>, exception: Exception?, deliveryAttempt: Int) {
            logger.info(
                "Delivery attempt {} failed for record from partition {} offset {}: {}",
                deliveryAttempt, record.partition(), record.offset(), exception?.cause?.message ?: exception?.message,
            )
        }

        override fun recovered(record: ConsumerRecord<*, *>, exception: Exception?) {
            alertIngestionMetrics.recordDeadLettered()
            logger.warn(
                "Sent record from partition {} offset {} to {}: {}",
                record.partition(), record.offset(), deadLetterTopic, exception?.cause?.message ?: exception?.message,
            )
        }
    }

    companion object {
        private const val PARTITION_CHOSEN_BY_KEY = -1
        private const val MAX_RETRIES = 4
        private const val INITIAL_RETRY_INTERVAL_MILLIS = 500L
        private const val RETRY_MULTIPLIER = 2.0
        private const val MAX_RETRY_INTERVAL_MILLIS = 5_000L
    }
}
