package com.welfare.app.util

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PBKDF2-HMAC-SHA256 password hashing. No external dependencies.
 *
 * For a real production app you'd use Argon2id or BCrypt — PBKDF2 with 120k iterations is fine
 * for a student project on-device.
 */
object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LEN = 256
    private const val ALGO = "PBKDF2WithHmacSHA256"

    data class Hashed(val hashB64: String, val saltB64: String)

    fun hash(password: String, saltBytes: ByteArray = newSalt()): Hashed {
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LEN)
        val key = SecretKeyFactory.getInstance(ALGO).generateSecret(spec).encoded
        return Hashed(
            hashB64 = Base64.encodeToString(key, Base64.NO_WRAP),
            saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        )
    }

    fun verify(password: String, hashB64: String, saltB64: String): Boolean {
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val (computed, _) = hash(password, salt)
        // constant-time comparison
        val a = computed.toByteArray()
        val b = hashB64.toByteArray()
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }

    private fun newSalt(): ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }
}
