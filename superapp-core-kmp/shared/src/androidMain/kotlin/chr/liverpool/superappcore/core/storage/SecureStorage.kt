package chr.liverpool.superappcore.core.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Implementación Android de SecureStorage usando EncryptedSharedPreferences.
 *
 * Usa el mismo alias que flutter_secure_storage para compatibilidad.
 */
@Suppress("DEPRECATION")  // ← Suprimir warning de deprecation (sigue siendo funcional)
actual class SecureStorage(private val context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "FlutterSecureStorage",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    actual suspend fun save(key: String, value: String) = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().putString(key, value).apply()
        } catch (e: Exception) {
            throw StorageException("Error al guardar: ${e.message}", e)
        }
    }

    actual suspend fun get(key: String): String? = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.getString(key, null)
        } catch (e: Exception) {
            throw StorageException("Error al leer: ${e.message}", e)
        }
    }

    actual suspend fun remove(key: String) = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().remove(key).apply()
        } catch (e: Exception) {
            throw StorageException("Error al eliminar: ${e.message}", e)
        }
    }

    actual suspend fun clear() = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().clear().apply()
        } catch (e: Exception) {
            throw StorageException("Error al limpiar: ${e.message}", e)
        }
    }
}

/**
 * Excepción personalizada para errores de storage.
 */
class StorageException(message: String, cause: Throwable? = null) : Exception(message, cause)