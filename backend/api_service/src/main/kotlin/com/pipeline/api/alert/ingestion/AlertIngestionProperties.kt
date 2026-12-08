package com.pipeline.api.alert.ingestion

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("alert-ingestion")
data class AlertIngestionProperties(
    val topic: String,
    val deadLetterTopic: String,
)
