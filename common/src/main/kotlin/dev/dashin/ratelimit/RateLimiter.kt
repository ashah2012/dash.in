package dev.dashin.ratelimit

import dev.dashin.ratelimit.RateLimitProperties.LimitSpec
import io.github.bucket4j.Bandwidth
import io.github.bucket4j.BucketConfiguration
import io.github.bucket4j.distributed.proxy.ProxyManager
import org.springframework.stereotype.Component
import java.util.function.Supplier

/**
 * Tries to consume a single token from the distributed bucket identified by
 * [bucketKey]. Returns true if allowed, false if the limit is exceeded.
 */
@Component
class RateLimiter(
    private val proxyManager: ProxyManager<String>,
) {

    fun tryConsume(bucketKey: String, spec: LimitSpec): Boolean {
        val configSupplier = Supplier { configurationFor(spec) }
        val bucket = proxyManager.builder().build(bucketKey, configSupplier)
        return bucket.tryConsume(1)
    }

    private fun configurationFor(spec: LimitSpec): BucketConfiguration {
        val limit = Bandwidth.builder()
            .capacity(spec.capacity)
            .refillGreedy(spec.capacity, spec.period)
            .build()
        return BucketConfiguration.builder().addLimit(limit).build()
    }
}
