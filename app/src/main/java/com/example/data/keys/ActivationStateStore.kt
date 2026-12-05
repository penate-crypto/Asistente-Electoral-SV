package com.example.data.keys

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.activationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "asistente_electoral_activation_store"
)

interface ActivationCipher {
    fun encrypt(plaintext: ByteArray): ByteArray
    fun decrypt(ciphertextWithIv: ByteArray): ByteArray
}

/**
 * Encrypts and decrypts local activation state using an AES-256-GCM key managed by Android Keystore.
 */
object AndroidKeystoreCipher : ActivationCipher {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "asistente_electoral_activation_aes_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH_BYTES = 12
    private const val TAG_LENGTH_BITS = 128

    @Synchronized
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    override fun encrypt(plaintext: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plaintext)
        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
        return combined
    }

    override fun decrypt(ciphertextWithIv: ByteArray): ByteArray {
        require(ciphertextWithIv.size > IV_LENGTH_BYTES) { "Invalid encrypted payload" }
        val iv = ciphertextWithIv.copyOfRange(0, IV_LENGTH_BYTES)
        val encrypted = ciphertextWithIv.copyOfRange(IV_LENGTH_BYTES, ciphertextWithIv.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
        return cipher.doFinal(encrypted)
    }
}

/**
 * Persists an encrypted activation token in Jetpack DataStore Preferences backed by Android Keystore.
 */
class ActivationStateStore(
    private val context: Context,
    private val cipher: ActivationCipher = AndroidKeystoreCipher
) {
    private val dataStore = context.applicationContext.activationDataStore

    fun isActivatedFlow(): Flow<Boolean> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            decodeActivated(prefs[KEY_ACTIVATION_BLOB])
        }

    suspend fun isActivated(): Boolean = withContext(Dispatchers.IO) {
        val blob = dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .first()[KEY_ACTIVATION_BLOB]
        decodeActivated(blob)
    }

    suspend fun saveActivated(codeHashPrefix: String, activatedAtEpoch: Long = System.currentTimeMillis() / 1000L) {
        withContext(Dispatchers.IO) {
            val payload = "$PAYLOAD_PREFIX|$activatedAtEpoch|${codeHashPrefix.take(12)}"
            val encrypted = cipher.encrypt(payload.toByteArray(Charsets.UTF_8))
            val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
            dataStore.edit { prefs ->
                prefs[KEY_ACTIVATION_BLOB] = encoded
            }
        }
    }

    suspend fun clearActivation() {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs.remove(KEY_ACTIVATION_BLOB)
            }
        }
    }

    private fun decodeActivated(encoded: String?): Boolean {
        if (encoded.isNullOrBlank()) return false
        return try {
            val raw = Base64.decode(encoded, Base64.NO_WRAP)
            val plaintext = cipher.decrypt(raw).toString(Charsets.UTF_8)
            val parts = plaintext.split("|")
            parts.size >= 3 && parts[0] == PAYLOAD_PREFIX && parts[1].toLongOrNull() != null
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val PAYLOAD_PREFIX = "ACTIVATED_V1"
        private val KEY_ACTIVATION_BLOB = stringPreferencesKey("activation_state_enc_v1")
    }
}
