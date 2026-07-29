package com.elitefairway.golf.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Local password hashing for the on-device credential store.
 *
 * Stores `iterations:saltBase64:hashBase64` using PBKDF2WithHmacSHA256 with a random
 * per-user salt, so two users with the same password never produce the same hash and
 * a leaked hash can't be attacked with a precomputed table.
 *
 * Note: for a production backend you would delegate authentication to a server using
 * bcrypt/argon2 instead of hashing on-device.
 */
object PasswordHasher {

    private const val ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16

    // Recognized only for verifying accounts created before per-user salts were introduced.
    private const val LEGACY_SALT = "elite_fairway::v1"

    fun hash(password: String): String {
        val salt = ByteArray(SALT_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2(password, salt, ITERATIONS)
        return "$ITERATIONS:${salt.toBase64()}:${hash.toBase64()}"
    }

    fun verify(password: String, expectedHash: String): Boolean {
        val parts = expectedHash.split(":")
        if (parts.size != 3) return verifyLegacy(password, expectedHash)
        val iterations = parts[0].toIntOrNull() ?: return false
        val salt = parts[1].fromBase64() ?: return false
        val expected = parts[2]
        val actual = pbkdf2(password, salt, iterations).toBase64()
        return constantTimeEquals(actual, expected)
    }

    private fun verifyLegacy(password: String, expectedHash: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((LEGACY_SALT + password).toByteArray(Charsets.UTF_8))
        val actual = bytes.joinToString("") { "%02x".format(it) }
        return constantTimeEquals(actual, expectedHash)
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))

    private fun ByteArray.toBase64(): String =
        android.util.Base64.encodeToString(this, android.util.Base64.NO_WRAP)

    private fun String.fromBase64(): ByteArray? = try {
        android.util.Base64.decode(this, android.util.Base64.NO_WRAP)
    } catch (e: IllegalArgumentException) {
        null
    }
}
