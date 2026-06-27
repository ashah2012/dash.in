package dev.dashin.ratelimit

import jakarta.servlet.http.HttpServletRequest

/**
 * Best-effort client IP. Behind a proxy/ingress (Caddy, Azure Container Apps)
 * the real client is the first hop in X-Forwarded-For; otherwise the socket
 * address. Used only as a rate-limit bucket key, not for security decisions.
 */
object ClientIp {
    fun of(request: HttpServletRequest): String {
        val forwarded = request.getHeader("X-Forwarded-For")
        if (!forwarded.isNullOrBlank()) {
            return forwarded.substringBefore(',').trim()
        }
        return request.remoteAddr ?: "unknown"
    }
}
