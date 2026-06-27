package dev.dashin.redirect

import dev.dashin.ratelimit.ClientIp
import dev.dashin.ratelimit.RateLimitProperties
import dev.dashin.ratelimit.RateLimiter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

/** Per-IP token-bucket limit on the redirect hot path; 429 when exceeded. */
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
        val key = "rl:redirect:${ClientIp.of(request)}"
        if (rateLimiter.tryConsume(key, properties.redirectPerIp)) {
            return true
        }
        response.status = HttpStatus.TOO_MANY_REQUESTS.value()
        return false
    }
}
