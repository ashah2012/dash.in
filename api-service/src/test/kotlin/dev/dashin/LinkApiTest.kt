package dev.dashin

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.postForEntity
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType

class LinkApiTest @Autowired constructor(
    private val rest: TestRestTemplate,
) : AbstractIntegrationTest() {

    @Test
    fun `create returns a 7-char key and short url`() {
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val body = """{"longUrl":"https://example.com/a/b/c"}"""

        val resp = rest.postForEntity<String>("/api/links", HttpEntity(body, headers))

        assertThat(resp.statusCode.value()).isEqualTo(201)
        val key = Regex("\"key\"\\s*:\\s*\"([^\"]+)\"").find(resp.body!!)!!.groupValues[1]
        assertThat(key).hasSize(7)
        assertThat(resp.body).contains("\"shortUrl\"").contains(key)
    }
}
