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
import java.time.OffsetDateTime

class LinkFlowTest @Autowired constructor(
    private val linkRepository: LinkRepository,
) : AbstractPgIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    // followRedirects(NEVER) so we can assert the 302 instead of chasing it.
    private val http: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NEVER)
        .build()

    private fun base() = "http://localhost:$port"

    @Test
    fun `create then redirect`() {
        val longUrl = "https://example.com/some/very/long/path?a=1&b=2"

        val createResp = http.send(
            HttpRequest.newBuilder(URI.create("${base()}/api/links"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""{"longUrl":"$longUrl"}"""))
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

        assertThat(createResp.statusCode()).isEqualTo(201)
        val key = Regex("\"key\"\\s*:\\s*\"([^\"]+)\"").find(createResp.body())!!.groupValues[1]
        assertThat(key).hasSize(7)

        val redirectResp = http.send(
            HttpRequest.newBuilder(URI.create("${base()}/$key")).GET().build(),
            HttpResponse.BodyHandlers.discarding(),
        )

        assertThat(redirectResp.statusCode()).isEqualTo(302)
        assertThat(redirectResp.headers().firstValue("Location")).hasValue(longUrl)
    }

    @Test
    fun `unknown key 404s`() {
        val resp = http.send(
            HttpRequest.newBuilder(URI.create("${base()}/doesnotexist")).GET().build(),
            HttpResponse.BodyHandlers.discarding(),
        )
        assertThat(resp.statusCode()).isEqualTo(404)
    }

    @Test
    fun `inactive link 404s`() {
        val link = linkRepository.save(
            Link(shortKey = "inact01", longUrl = "https://example.com/x", isActive = false),
        )
        assertThat(get(link.shortKey)).isEqualTo(404)
    }

    @Test
    fun `expired link 404s`() {
        val link = linkRepository.save(
            Link(
                shortKey = "exprd01",
                longUrl = "https://example.com/y",
                expiresAt = OffsetDateTime.now().minusHours(1),
            ),
        )
        assertThat(get(link.shortKey)).isEqualTo(404)
    }

    private fun get(key: String): Int =
        http.send(
            HttpRequest.newBuilder(URI.create("${base()}/$key")).GET().build(),
            HttpResponse.BodyHandlers.discarding(),
        ).statusCode()
}
