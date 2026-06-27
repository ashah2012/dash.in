package dev.dashin

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class RateLimitTest @Autowired constructor() : AbstractIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    private val http: HttpClient = HttpClient.newHttpClient()

    @Test
    fun `anonymous create is limited per IP`() {
        val capacity = 5 // app.rate-limit.create-per-ip.capacity
        val ip = "198.51.100.22"

        repeat(capacity) {
            assertThat(post(ip = ip).statusCode()).isEqualTo(201)
        }
        assertThat(post(ip = ip).statusCode()).isEqualTo(429)
    }

    @Test
    fun `api-key create uses its own higher-limit bucket`() {
        val capacity = 3 // app.rate-limit.create-per-api-key.capacity
        val apiKey = "test-key-abc"

        repeat(capacity) {
            assertThat(post(apiKey = apiKey).statusCode()).isEqualTo(201)
        }
        assertThat(post(apiKey = apiKey).statusCode()).isEqualTo(429)
    }

    private fun post(ip: String? = null, apiKey: String? = null): HttpResponse<Void> {
        val builder = HttpRequest.newBuilder(URI.create("http://localhost:$port/api/links"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""{"longUrl":"https://example.com/x"}"""))
        ip?.let { builder.header("X-Forwarded-For", it) }
        apiKey?.let { builder.header("X-Api-Key", it) }
        return http.send(builder.build(), HttpResponse.BodyHandlers.discarding())
    }
}
