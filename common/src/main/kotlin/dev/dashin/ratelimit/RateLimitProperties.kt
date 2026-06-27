package dev.dashin.ratelimit

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/**
 * Configurable token-bucket limits (capacity tokens, refilled greedily over the
 * period). Kept in config — not hardcoded — so plan-tier gating (#11) can adjust
 * them later. Each spec is `capacity` requests per `period`.
 */
@ConfigurationProperties(prefix = "app.rate-limit")
data class RateLimitProperties(
    /** Per-IP limit on the redirect hot path. Generous; protects against scraping floods. */
    val redirectPerIp: LimitSpec = LimitSpec(capacity = 600, period = Duration.ofMinutes(1)),
    /** Per-IP limit on anonymous link creation. */
    val createPerIp: LimitSpec = LimitSpec(capacity = 20, period = Duration.ofMinutes(1)),
    /** Per-API-key limit on programmatic link creation (higher than anonymous). */
    val createPerApiKey: LimitSpec = LimitSpec(capacity = 120, period = Duration.ofMinutes(1)),
) {
    data class LimitSpec(
        val capacity: Long,
        val period: Duration,
    )
}
