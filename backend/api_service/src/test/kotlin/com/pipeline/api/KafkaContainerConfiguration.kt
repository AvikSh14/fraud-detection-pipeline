package com.pipeline.api

import com.pipeline.api.alert.ingestion.AlertIngestionProperties
import org.apache.kafka.clients.admin.NewTopic
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.kafka.KafkaContainer

@TestConfiguration(proxyBeanMethods = false)
class KafkaContainerConfiguration {

    @Bean
    @ServiceConnection
    fun kafkaContainer(): KafkaContainer = KafkaContainer("apache/kafka:3.8.1")

    @Bean
    fun alertsTopic(properties: AlertIngestionProperties): NewTopic =
        NewTopic(properties.topic, PARTITIONS, REPLICATION_FACTOR)

    @Bean
    fun alertsDeadLetterTopic(properties: AlertIngestionProperties): NewTopic =
        NewTopic(properties.deadLetterTopic, PARTITIONS, REPLICATION_FACTOR)

    companion object {
        private const val PARTITIONS = 3
        private const val REPLICATION_FACTOR: Short = 1
    }
}
