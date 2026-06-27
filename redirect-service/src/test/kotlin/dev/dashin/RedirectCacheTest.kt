package dev.dashin

import dev.dashin.link.Link
import dev.dashin.link.LinkRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.clearInvocations
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.SpyBean
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.data.redis.core.StringRedisTemplate
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.OffsetDateTime

class RedirectCacheTest @Autowired constructor(
    private val linkRepository: LinkRepository,
    private val redis: StringRedisTemplate,
) : AbstractIntegrationTest() {

    // Spy so we can assert how often the redirect path falls through to Postgres.
    @SpyBean
    private lateinit var repoSpy: LinkRepository

    @LocalServerPort
    private var port: Int = 0

    private val http: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NEVER)
        .build()

    @BeforeEach
    fun resetSpy() = clearInvocations(repoSpy)

    @Test
    fun `cache miss populates 6h TTL, hit avoids DB`() {
        val url = "https://example.com/cached"
        linkRepository.save(Link(shortKey = "cache01", longUrl = url))

        // First request: miss → DB → populate cache.
        assertThat(get("cache01").statusCode()).isEqualTo(302)
        assertThat(redis.opsForValue().get("u:cache01")).isEqualTo(url)
        val ttl = redis.getExpire("u:cache01")
        assertThat(ttl).isGreaterThan(0).isLessThanOrEqualTo(6 * 3600)

        // Second request served entirely from cache.
        val second = get("cache01")
        assertThat(second.statusCode()).isEqualTo(302)
        assertThat(second.headers().firstValue("Location")).hasValue(url)

        verify(repoSpy, times(1)).findActiveUrlByKey("cache01")
    }

    @Test
    fun `unknown key is negatively cached and not re-queried`() {
        assertThat(get("ghost01").statusCode()).isEqualTo(404)
        // Negative entry present with a short TTL.
        assertThat(redis.hasKey("u:ghost01")).isTrue()
        val ttl = redis.getExpire("u:ghost01")
        assertThat(ttl).isGreaterThan(0).isLessThanOrEqualTo(120)

        assertThat(get("ghost01").statusCode()).isEqualTo(404)
        // Second 404 served from the negative cache — DB hit only once.
        verify(repoSpy, times(1)).findActiveUrlByKey("ghost01")
    }

    @Test
    fun `expired link 404s`() {
        linkRepository.save(
            Link(
                shortKey = "exp0001",
                longUrl = "https://example.com/old",
                expiresAt = OffsetDateTime.now().minusHours(1),
            ),
        )
        assertThat(get("exp0001").statusCode()).isEqualTo(404)
    }

    private fun get(key: String): HttpResponse<Void> =
        http.send(
            HttpRequest.newBuilder(URI.create("http://localhost:$port/$key")).GET().build(),
            HttpResponse.BodyHandlers.discarding(),
        )
}
