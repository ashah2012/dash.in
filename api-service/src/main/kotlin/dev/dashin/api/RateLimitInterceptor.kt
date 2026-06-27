package dev.dashin.api

import dev.dashin.ratelimit.ClientIp
import dev.dashin.ratelimit.RateLimitProperties
import dev.dashin.ratelimit.RateLimiter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

/**
 * Rate limits link creation (POST /api/links). Programmatic callers presenting
 * an API key get their own, higher per-key bucket; anonymous callers are limited
 * per IP. 429 when exceeded.
 *
 * NOTE: the per-key bucket is keyed on the raw `X-Api-Key` header today. Binding
 * keys to users and plan tiers (free/pro/team) lands with the api_key work (#11);
 * the limits are already config-driven so that gating only changes properties.
 */
@Component
class RateLimitInterceptor(
    private val rateLimiter: RateLimiter,
    private val properties: RateLimitProperties,
) : HandlerInterceptor {

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
    ): Boolean {
        // Only the create endpoint is guarded; other methods/paths pass through.
        if (!request.method.equals("POST", ignoreCase = true)) {
            return true
        }

        val apiKey = request.getHeader(API_KEY_HEADER)?.takeIf { it.isNotBlank() }
        val (bucketKey, spec) = if (apiKey != null) {
            "rl:create:key:$apiKey" to properties.createPerApiKey
        } else {
            "rl:create:ip:${ClientIp.of(request)}" to properties.createPerIp
        }

        if (rateLimiter.tryConsume(bucketKey, spec)) {
            return true
        }
        response.status = HttpStatus.TOO_MANY_REQUESTS.value()
        return false
    }

    companion object {
        const val API_KEY_HEADER = "X-Api-Key"
    }
}
