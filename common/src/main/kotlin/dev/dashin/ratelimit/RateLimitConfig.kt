package dev.dashin.ratelimit

import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy
import io.github.bucket4j.distributed.proxy.ProxyManager
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager
import io.lettuce.core.RedisClient
import io.lettuce.core.RedisURI
import io.lettuce.core.api.StatefulRedisConnection
import io.lettuce.core.codec.ByteArrayCodec
import io.lettuce.core.codec.RedisCodec
import io.lettuce.core.codec.StringCodec
import org.springframework.boot.autoconfigure.data.redis.RedisConnectionDetails
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

/**
 * Wires Bucket4j to Redis via a dedicated Lettuce connection. Token-bucket state
 * lives in Redis so limits are shared across all horizontally-scaled instances.
 * Reuses the same Redis the cache uses (host/port from Spring's connection details).
 */
@Configuration
class RateLimitConfig {

    @Bean(destroyMethod = "shutdown")
    fun rateLimitRedisClient(details: RedisConnectionDetails): RedisClient {
        val standalone = requireNotNull(details.standalone) {
            "Rate limiting requires a standalone Redis connection"
        }
        return RedisClient.create(RedisURI.builder().withHost(standalone.host).withPort(standalone.port).build())
    }

    @Bean(destroyMethod = "close")
    fun rateLimitRedisConnection(
        client: RedisClient,
    ): StatefulRedisConnection<String, ByteArray> =
        client.connect(RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE))

    @Bean
    fun rateLimitProxyManager(
        connection: StatefulRedisConnection<String, ByteArray>,
    ): ProxyManager<String> =
        LettuceBasedProxyManager.builderFor(connection)
            .withExpirationStrategy(
                ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofMinutes(10)),
            )
            .build()
}
