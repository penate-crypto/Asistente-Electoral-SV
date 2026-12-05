package com.example.data.keys

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.Locale

sealed interface LocalCodeRedeemResult {
    data object Success : LocalCodeRedeemResult
    data object AlreadyUsed : LocalCodeRedeemResult
    data object InvalidCode : LocalCodeRedeemResult
}

class LocalKeyValidator(
    private val localKeyDao: LocalKeyDao
) {
    suspend fun redeemOnce(codigoIngresado: String): LocalCodeRedeemResult =
        withContext(Dispatchers.IO) {
            val normalized = normalizeCode(codigoIngresado)
            if (normalized.isEmpty() || normalized.length > MAX_CODE_LENGTH) {
                return@withContext LocalCodeRedeemResult.InvalidCode
            }

            val codeHash = sha256Hex(normalized)
            val epochSeconds = System.currentTimeMillis() / 1000L

            when (localKeyDao.redeemAtomically(codeHash, epochSeconds)) {
                RedeemAtomicOutcome.REDEEMED -> LocalCodeRedeemResult.Success
                RedeemAtomicOutcome.ALREADY_USED -> LocalCodeRedeemResult.AlreadyUsed
                RedeemAtomicOutcome.INVALID -> LocalCodeRedeemResult.InvalidCode
            }
        }

    companion object {
        private const val MAX_CODE_LENGTH = 128

        fun normalizeCode(raw: String): String =
            raw.trim().uppercase(Locale.ROOT)

        fun sha256Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
            val builder = StringBuilder(digest.size * 2)
            for (byte in digest) {
                builder.append(String.format(Locale.ROOT, "%02x", byte))
            }
            return builder.toString()
        }
    }
}
