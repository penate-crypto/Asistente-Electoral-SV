package com.example.data.keys

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

/**
 * End-to-end local activation tests covering Step 4:
 * 1. First launch copies assets/keys.db cleanly and redeems JRVPSSC1493 (is_used = 1).
 * 2. Second use of JRVPSSC1493 returns AlreadyUsed.
 * 3. Non-existent code returns InvalidCode in milliseconds.
 * 4. Restarting the app reads persisted encrypted state and enters directly.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalKeysActivationTest {

    private lateinit var context: Context
    private lateinit var database: LocalKeysDatabase
    private lateinit var testCipher: TestAesGcmCipher

    private class TestAesGcmCipher : ActivationCipher {
        private val secretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        private val random = SecureRandom()

        override fun encrypt(plaintext: ByteArray): ByteArray {
            val iv = ByteArray(12).also { random.nextBytes(it) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            return iv + cipher.doFinal(plaintext)
        }

        override fun decrypt(ciphertextWithIv: ByteArray): ByteArray {
            val iv = ciphertextWithIv.copyOfRange(0, 12)
            val encrypted = ciphertextWithIv.copyOfRange(12, ciphertextWithIv.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            return cipher.doFinal(encrypted)
        }
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase("test_app_local_keys.db")
        testCipher = TestAesGcmCipher()
        database = Room.databaseBuilder(
            context,
            LocalKeysDatabase::class.java,
            "test_app_local_keys.db"
        )
            .createFromAsset("keys.db")
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase("test_app_local_keys.db")
    }

    @Test
    fun fullActivationLifecycle_withPrePopulatedKeysDb() = runBlocking {
        val store = ActivationStateStore(context, cipher = testCipher)
        store.clearActivation()
        assertFalse(store.isActivated())

        val repository = LocalKeyRepository(database.localKeyDao(), store)

        // 1. First launch: valid code JRVPSSC1493 succeeds and sets is_used = 1
        val firstResult = repository.redeemAndActivate("JRVPSSC1493")
        assertEquals(LocalCodeRedeemResult.Success, firstResult)

        val hash = LocalKeyValidator.sha256Hex("JRVPSSC1493")
        val rowAfterRedeem = database.localKeyDao().findByHash(hash)
        assertNotNull(rowAfterRedeem)
        assertEquals(1, rowAfterRedeem!!.isUsed)
        assertNotNull(rowAfterRedeem.usedAtEpoch)
        assertTrue(repository.isActivated())

        // 2. Second use of JRVPSSC1493 returns AlreadyUsed
        val secondResult = repository.redeemAndActivate("JRVPSSC1493")
        assertEquals(LocalCodeRedeemResult.AlreadyUsed, secondResult)

        // 3. Non-existent code returns InvalidCode within milliseconds
        val startMs = System.currentTimeMillis()
        val invalidResult = repository.redeemAndActivate("INVALIDO99999")
        val elapsedMs = System.currentTimeMillis() - startMs
        assertEquals(LocalCodeRedeemResult.InvalidCode, invalidResult)
        assertTrue("Expected fast invalid check, took ${elapsedMs}ms", elapsedMs < 1000L)

        // 4. App restart simulation: new store & repository instance reads encrypted state
        val restartedStore = ActivationStateStore(context, cipher = testCipher)
        val restartedRepo = LocalKeyRepository(database.localKeyDao(), restartedStore)
        assertTrue(restartedRepo.isActivated())
    }
}
