package dev.dashin.redirect

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Fire-and-forget click logging. The redirect path MUST never block on this, so
 * work is handed to a bounded executor whose saturation policy *discards* rather
 * than runs-on-caller — under a flood we drop click samples, never the redirect.
 *
 * This is a placeholder sink (logs at debug). The durable async analytics
 * pipeline is issues #10 (consumer + charts) and #14 (Event Hubs at scale).
 */
@Component
class ClickPublisher {

    private val log = LoggerFactory.getLogger(javaClass)

    private val executor = ThreadPoolExecutor(
        1, 2,
        60, TimeUnit.SECONDS,
        ArrayBlockingQueue(10_000),
        // Never block the redirect thread; shed load instead.
        ThreadPoolExecutor.DiscardPolicy(),
    )

    fun publish(key: String) {
        executor.execute {
            // TODO(#10): enqueue to the analytics buffer instead of logging.
            log.debug("click key={}", key)
        }
    }
}
