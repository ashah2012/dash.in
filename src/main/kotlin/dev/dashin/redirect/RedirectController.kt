package dev.dashin.redirect

import dev.dashin.link.LinkRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
class RedirectController(
    private val linkRepository: LinkRepository,
) {

    /**
     * Redirect hot path. Looks the key up in Postgres (respecting is_active /
     * expires_at) and 302s to the long URL, or 404s if not found.
     *
     * 302 (not 301) so browsers don't cache the redirect and repeat clicks keep
     * counting. Redis caching + async click logging land in Phase 1 (issue #4).
     */
    @GetMapping("/{key}")
    fun redirect(@PathVariable key: String): ResponseEntity<Void> {
        val url = linkRepository.findActiveUrlByKey(key)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create(url))
            .build()
    }
}
