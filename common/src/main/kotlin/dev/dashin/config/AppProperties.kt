package dev.dashin.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app")
data class AppProperties(
    /** Base URL used to build the short URL returned to clients (no trailing slash). */
    val baseUrl: String = "http://localhost:8080",
    val cache: Cache = Cache(),
) {
    data class Cache(
        /** TTL for a resolved long URL on the redirect hot path. */
        val positiveTtl: Duration = Duration.ofHours(6),
        /** Short TTL for "key doesn't exist" entries, so floods for missing keys don't hammer Postgres. */
        val negativeTtl: Duration = Duration.ofSeconds(60),
    )
}
