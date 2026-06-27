package dev.dashin.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app")
data class AppProperties(
    /** Base URL used to build the short URL returned to clients (no trailing slash). */
    val baseUrl: String = "http://localhost:8080",
)
