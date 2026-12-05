package com.example.data.keys

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

/**
 * Pure JVM unit tests for single-use activation code validation, hashing, and AES-GCM payload integrity.
 */
class LocalKeyValidatorUnitTest {

    private class InMemoryLocalKeyDao(
        initialEntities: List<LocalKeyEntity>
    ) : LocalKeyDao {
        private val entries = MutableStateFlow(
            initialEntities.associateBy { it.codeHash }
        )

        override suspend fun findByHash(codeHash: String): LocalKeyEntity? =
            entries.value[codeHash]

        override suspend fun markAsUsedIfUnused(codeHash: String, usedAtEpoch: Long): Int {
            val current = entries.value[codeHash] ?: return 0
            if (current.isUsed != 0) return 0
            entries.value = entries.value + (
                codeHash to current.copy(isUsed = 1, usedAtEpoch = usedAtEpoch)
            )
            return 1
        }

        override fun observeUsedCount(): Flow<Int> =
            entries.map { map -> map.values.count { it.isUsed == 1 } }
    }

    private class JvmAesGcmCipher : ActivationCipher {
        private val secretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        private val random = SecureRandom()

        override fun encrypt(plaintext: ByteArray): ByteArray {
            val iv = ByteArray(12).also { random.nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val encrypted = cipher.doFinal(plaintext)
            return iv + encrypted
        }

        override fun decrypt(ciphertextWithIv: ByteArray): ByteArray {
            require(ciphertextWithIv.size > 12)
            val iv = ciphertextWithIv.copyOfRange(0, 12)
            val ciphertext = ciphertextWithIv.copyOfRange(12, ciphertextWithIv.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            return cipher.doFinal(ciphertext)
        }
    }

    @Test
    fun validCode_jrvpssc1493_matchesPrePopulatedSha256Hash() {
        val hash = LocalKeyValidator.sha256Hex(LocalKeyValidator.normalizeCode("JRVPSSC1493"))
        assertEquals(
            "072cd8c4a7363e696649c9c0e27f9d356837b4f0be2e40ec1245e0897d55933b",
            hash
        )
    }

    @Test
    fun firstUseRedeemsAndMarksUsed_secondUseReturnsAlreadyUsed() = runBlocking {
        val knownHash = LocalKeyValidator.sha256Hex("JRVPSSC1493")
        val dao = InMemoryLocalKeyDao(
            listOf(LocalKeyEntity(id = 66L, codeHash = knownHash, isUsed = 0, usedAtEpoch = null))
        )
        val validator = LocalKeyValidator(dao)

        val firstResult = validator.redeemOnce("JRVPSSC1493")
        assertEquals(LocalCodeRedeemResult.Success, firstResult)

        val storedAfterFirst = dao.findByHash(knownHash)
        assertNotNull(storedAfterFirst)
        assertEquals(1, storedAfterFirst!!.isUsed)
        assertNotNull(storedAfterFirst.usedAtEpoch)

        val secondResult = validator.redeemOnce("JRVPSSC1493")
        assertEquals(LocalCodeRedeemResult.AlreadyUsed, secondResult)

        val normalizedRetry = validator.redeemOnce("  jrvpssc1493  ")
        assertEquals(LocalCodeRedeemResult.AlreadyUsed, normalizedRetry)
    }

    @Test
    fun nonExistentOrBlankCode_returnsInvalidCodeFast() = runBlocking {
        val knownHash = LocalKeyValidator.sha256Hex("JRVPSSC1493")
        val dao = InMemoryLocalKeyDao(
            listOf(LocalKeyEntity(id = 66L, codeHash = knownHash, isUsed = 0, usedAtEpoch = null))
        )
        val validator = LocalKeyValidator(dao)

        val startNanos = System.nanoTime()
        val result = validator.redeemOnce("CODIGO_INEXISTENTE_9999")
        val elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L

        assertEquals(LocalCodeRedeemResult.InvalidCode, result)
        assertTrue("Expected fast validation (<500ms), took ${elapsedMillis}ms", elapsedMillis < 500L)
        assertEquals(LocalCodeRedeemResult.InvalidCode, validator.redeemOnce(""))
        assertEquals(LocalCodeRedeemResult.InvalidCode, validator.redeemOnce("   "))
    }

    @Test
    fun aesGcmActivationCipher_roundTripsAndRejectsTampering() {
        val cipher = JvmAesGcmCipher()
        val payload = "ACTIVATED_V1|1796400000|072cd8c4a736".toByteArray(Charsets.UTF_8)

        val enc1 = cipher.encrypt(payload)
        val enc2 = cipher.encrypt(payload)
        assertNotEquals(enc1.toList(), enc2.toList())
        assertEquals(payload.toString(Charsets.UTF_8), cipher.decrypt(enc1).toString(Charsets.UTF_8))

        val tampered = enc1.copyOf()
        tampered[tampered.lastIndex] = (tampered.last().toInt() xor 0xFF).toByte()
        var failed = false
        try {
            cipher.decrypt(tampered)
        } catch (_: Exception) {
            failed = true
        }
        assertTrue("Tampered ciphertext must fail authentication tag verification", failed)
    }
}
