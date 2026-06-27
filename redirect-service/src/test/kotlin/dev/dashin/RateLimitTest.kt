package dev.dashin

import dev.dashin.link.Link
import dev.dashin.link.LinkRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class RateLimitTest @Autowired constructor(
    private val linkRepository: LinkRepository,
) : AbstractIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    private val http: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NEVER)
        .build()

    @Test
    fun `per-IP redirect limit returns 429 once exhausted`() {
        linkRepository.save(Link(shortKey = "rlimit1", longUrl = "https://example.com/rl"))
        val capacity = 20 // matches test config app.rate-limit.redirect-per-ip.capacity
        val ip = "203.0.113.7" // unique IP → its own bucket

        repeat(capacity) {
            assertThat(get("rlimit1", ip).statusCode()).isEqualTo(302)
        }
        assertThat(get("rlimit1", ip).statusCode()).isEqualTo(429)
    }

    private fun get(key: String, ip: String): HttpResponse<Void> =
        http.send(
            HttpRequest.newBuilder(URI.create("http://localhost:$port/$key"))
                .header("X-Forwarded-For", ip)
                .GET()
                .build(),
            HttpResponse.BodyHandlers.discarding(),
        )
}
