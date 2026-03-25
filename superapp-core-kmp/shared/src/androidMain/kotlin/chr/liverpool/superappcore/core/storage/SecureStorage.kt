package chr.liverpool.superappcore.core.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Variable global para mantener la referencia al contexto de la aplicación.
 * Se marca como 'lateinit' porque debe ser inicializada antes de cualquier operación de storage.
 */
private lateinit var appContext: Context

/**
 * Inicializa el contexto global de Android necesario para el almacenamiento.
 * Debe llamarse obligatoriamente desde la clase Application (onCreate) o antes de usar SecureStorage.
 */
fun initAndroidContext(context: Context) {
    appContext = context.applicationContext
}

/**
 * Fábrica (factory) que provee la implementación real de SecureStorage para Android.
 */
actual fun createSecureStorage(): SecureStorage {
    return AndroidSecureStorage(appContext)
}

/**
 * Implementación privada de SecureStorage basada en EncryptedSharedPreferences.
 *
 * Nota: MasterKey y EncryptedSharedPreferences están marcados como @Deprecated por Google,
 * pero aún no existe un reemplazo oficial estable. Se suprime el warning hasta que
 * se publique una alternativa. Revisar en futuras versiones de androidx.security.
 */
@Suppress("DEPRECATION")
private class AndroidSecureStorage(private val context: Context) : SecureStorage {

    /**
     * Crea o recupera la Llave Maestra (Master Key) para cifrado.
     * Esta llave se guarda de forma segura en el Keystore del sistema Android.
     */
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM) // Esquema de cifrado recomendado
        .build()

    /**
     * Instancia de SharedPreferences Cifradas.
     * - Las llaves (keys) se cifran con AES256_SIV.
     * - Los valores (values) se cifran con AES256_GCM.
     */
    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "FlutterSecureStorage", // Nombre del archivo XML de preferencias
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    /**
     * Guarda una cadena de texto de forma segura.
     * Ejecuta la operación en el hilo de IO (Entrada/Salida).
     */
    override suspend fun save(key: String, value: String) = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().putString(key, value).apply()
        } catch (e: Exception) {
            throw StorageException("Error al guardar la clave [$key]: ${e.message}", e)
        }
    }

    /**
     * Recupera un valor cifrado. Si no existe, devuelve null.
     */
    override suspend fun get(key: String): String? = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.getString(key, null)
        } catch (e: Exception) {
            throw StorageException("Error al leer la clave [$key]: ${e.message}", e)
        }
    }

    /**
     * Elimina una clave específica y su valor asociado.
     */
    override suspend fun remove(key: String) = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().remove(key).apply()
        } catch (e: Exception) {
            throw StorageException("Error al eliminar la clave [$key]: ${e.message}", e)
        }
    }

    /**
     * Borra absolutamente todos los datos guardados en este storage.
     */
    override suspend fun clear() = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().clear().apply()
        } catch (e: Exception) {
            throw StorageException("Error al limpiar el almacenamiento: ${e.message}", e)
        }
    }
}

/**
 * Excepción personalizada para manejar errores específicos de almacenamiento.
 */
class StorageException(message: String, cause: Throwable? = null) : Exception(message, cause)