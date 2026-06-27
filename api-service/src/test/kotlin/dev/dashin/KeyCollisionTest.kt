package dev.dashin

import dev.dashin.api.KeyGenerator
import dev.dashin.api.LinkService
import dev.dashin.link.Link
import dev.dashin.link.LinkRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.mock.mockito.MockBean

class KeyCollisionTest @Autowired constructor(
    private val linkService: LinkService,
    private val linkRepository: LinkRepository,
) : AbstractIntegrationTest() {

    // Replace the real generator so we can force a collision deterministically.
    @MockBean
    private lateinit var keyGenerator: KeyGenerator

    @Test
    fun `retries on short_key collision then succeeds`() {
        linkRepository.save(Link(shortKey = "DUPEKEY", longUrl = "https://example.com/existing"))
        whenever(keyGenerator.randomKey()).thenReturn("DUPEKEY", "FRESHK1")

        val link = linkService.shorten("https://example.com/new")

        assertThat(link.shortKey).isEqualTo("FRESHK1")
        verify(keyGenerator, times(2)).randomKey()
    }
}
