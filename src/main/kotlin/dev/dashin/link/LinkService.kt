package dev.dashin.link

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service

@Service
class LinkService(
    private val linkRepository: LinkRepository,
    private val keyGenerator: KeyGenerator,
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

    companion object {
        const val MAX_ATTEMPTS = 5
    }
}
