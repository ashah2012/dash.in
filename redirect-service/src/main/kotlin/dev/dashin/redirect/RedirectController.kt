package dev.dashin.redirect

import dev.dashin.cache.LinkCache
import dev.dashin.link.LinkRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
class RedirectController(
    private val cache: LinkCache,
    private val linkRepository: LinkRepository,
    private val clickPublisher: ClickPublisher,
) {

    /**
     * Redirect hot path:
     *  1. Read Redis first.
     *  2. On a miss, fall back to Postgres (respecting is_active / expires_at)
     *     and populate the cache — positive TTL for a hit, short negative TTL
     *     for a miss so floods for nonexistent keys don't hammer the DB.
     *  3. Log the click asynchronously (never blocks the redirect).
     *  4. 302 (not 301) so browsers don't cache it and repeat clicks keep counting.
     */
    @GetMapping("/{key}")
    fun redirect(@PathVariable key: String): ResponseEntity<Void> {
        val url = when (val cached = cache.lookup(key)) {
            is LinkCache.Lookup.Hit -> cached.url
            LinkCache.Lookup.NegativeHit -> return notFound()
            LinkCache.Lookup.Miss -> resolveAndCache(key) ?: return notFound()
        }
        clickPublisher.publish(key)
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build()
    }

    private fun resolveAndCache(key: String): String? {
        val url = linkRepository.findActiveUrlByKey(key)
        if (url == null) {
            cache.putNegative(key)
            return null
        }
        cache.putUrl(key, url)
        return url
    }

    private fun notFound(): ResponseEntity<Void> = ResponseEntity.notFound().build()
}
