package dev.dashin

import dev.dashin.api.LinkService
import dev.dashin.link.Link
import dev.dashin.link.LinkRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.core.StringRedisTemplate

/**
 * Acceptance for #4: mutating a link must evict the redirect cache so the hot
 * path re-reads Postgres on the next request.
 */
class CacheInvalidationTest @Autowired constructor(
    private val linkService: LinkService,
    private val linkRepository: LinkRepository,
    private val redis: StringRedisTemplate,
) : AbstractIntegrationTest() {

    @Test
    fun `updating the url evicts the cache`() {
        linkRepository.save(Link(shortKey = "upd0001", longUrl = "https://old.example.com"))
        redis.opsForValue().set("u:upd0001", "https://old.example.com")

        linkService.update("upd0001", longUrl = "https://new.example.com", isActive = null)

        assertThat(redis.hasKey("u:upd0001")).isFalse()
        assertThat(linkRepository.findByShortKey("upd0001")!!.longUrl).isEqualTo("https://new.example.com")
    }

    @Test
    fun `deactivating evicts the cache`() {
        linkRepository.save(Link(shortKey = "deac001", longUrl = "https://x.example.com"))
        redis.opsForValue().set("u:deac001", "https://x.example.com")

        linkService.update("deac001", longUrl = null, isActive = false)

        assertThat(redis.hasKey("u:deac001")).isFalse()
    }

    @Test
    fun `deleting evicts the cache`() {
        linkRepository.save(Link(shortKey = "del0001", longUrl = "https://y.example.com"))
        redis.opsForValue().set("u:del0001", "https://y.example.com")

        val deleted = linkService.delete("del0001")

        assertThat(deleted).isTrue()
        assertThat(redis.hasKey("u:del0001")).isFalse()
        assertThat(linkRepository.findByShortKey("del0001")).isNull()
    }
}
