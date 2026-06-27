package dev.dashin.link

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface LinkRepository : JpaRepository<Link, Long> {

    /**
     * Returns the long URL for an active, non-expired link, or null if the key
     * is unknown / inactive / expired. Used by the redirect hot path.
     */
    @Query(
        """
        SELECT l.longUrl FROM Link l
        WHERE l.shortKey = :key
          AND l.isActive = true
          AND (l.expiresAt IS NULL OR l.expiresAt > CURRENT_TIMESTAMP)
        """,
    )
    fun findActiveUrlByKey(@Param("key") key: String): String?

    /** Full entity lookup by short key, used by the API service for mutations. */
    fun findByShortKey(shortKey: String): Link?
}
