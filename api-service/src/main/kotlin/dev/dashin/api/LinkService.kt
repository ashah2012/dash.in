package dev.dashin.api

import dev.dashin.cache.LinkCache
import dev.dashin.link.Link
import dev.dashin.link.LinkRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LinkService(
    private val linkRepository: LinkRepository,
    private val keyGenerator: KeyGenerator,
    private val cache: LinkCache,
) {

    /**
     * Generates a unique short key and persists the link. Relies on the
     * `short_key` UNIQUE constraint: on the rare collision the insert fails and
     * we retry with a fresh key, up to [MAX_ATTEMPTS] times.
     */
    fun shorten(longUrl: String, title: String? = null): Link {
        repeat(MAX_ATTEMPTS) {
            val link = Link(
                shortKey = keyGenerator.randomKey(),
                longUrl = longUrl,
                title = title,
            )
            try {
                return linkRepository.saveAndFlush(link)
            } catch (_: DataIntegrityViolationException) {
                // short_key collision — fall through and retry with a new key.
            }
        }
        throw IllegalStateException(
            "Could not generate a unique short key after $MAX_ATTEMPTS attempts",
        )
    }

    /**
     * Applies a partial update and evicts the redirect cache so the hot path
     * re-reads Postgres on the next request (URL change or deactivation must
     * take effect immediately).
     */
    @Transactional
    fun update(key: String, longUrl: String?, isActive: Boolean?): Link? {
        val link = linkRepository.findByShortKey(key) ?: return null
        longUrl?.let { link.longUrl = it.trim() }
        isActive?.let { link.isActive = it }
        val saved = linkRepository.save(link)
        cache.evict(key)
        return saved
    }

    /** Deletes the link and evicts the redirect cache. Idempotent. */
    @Transactional
    fun delete(key: String): Boolean {
        val link = linkRepository.findByShortKey(key) ?: return false
        linkRepository.delete(link)
        cache.evict(key)
        return true
    }

    companion object {
        const val MAX_ATTEMPTS = 5
    }
}
