package dev.dashin.link

import org.springframework.stereotype.Component
import java.util.concurrent.ThreadLocalRandom

/**
 * Random short-key generator (Option A — random + retry on collision).
 * At 7 chars (62^7 ≈ 3.5 trillion keys) collisions are negligible.
 */
@Component
class KeyGenerator {

    fun randomKey(len: Int = DEFAULT_KEY_LENGTH): String {
        val rnd = ThreadLocalRandom.current()
        val sb = StringBuilder(len)
        repeat(len) {
            sb.append(ALPHABET[rnd.nextInt(ALPHABET.length)])
        }
        return sb.toString()
    }

    companion object {
        const val DEFAULT_KEY_LENGTH = 7
        private const val ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    }
}
