package com.example.data.keys

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Coordinates single-use local key redemption (Room pre-populated from assets/keys.db)
 * with encrypted activation state persistence (Android Keystore + DataStore).
 */
class LocalKeyRepository(
    private val localKeyDao: LocalKeyDao,
    private val activationStateStore: ActivationStateStore
) {
    constructor(context: Context) : this(
        localKeyDao = LocalKeysDatabase.getInstance(context).localKeyDao(),
        activationStateStore = ActivationStateStore(context)
    )

    private val validator = LocalKeyValidator(localKeyDao)

    val isActivatedFlow: Flow<Boolean> = activationStateStore.isActivatedFlow()

    val usedKeysCountFlow: Flow<Int> = localKeyDao.observeUsedCount()

    suspend fun isActivated(): Boolean = activationStateStore.isActivated()

    suspend fun redeemAndActivate(codigoIngresado: String): LocalCodeRedeemResult =
        withContext(Dispatchers.IO) {
            val result = validator.redeemOnce(codigoIngresado)
            if (result is LocalCodeRedeemResult.Success) {
                val hashPrefix = LocalKeyValidator.sha256Hex(
                    LocalKeyValidator.normalizeCode(codigoIngresado)
                ).take(12)
                activationStateStore.saveActivated(codeHashPrefix = hashPrefix)
            }
            result
        }

    suspend fun clearActivation() {
        activationStateStore.clearActivation()
    }
}
