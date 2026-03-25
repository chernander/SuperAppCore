package chr.liverpool.superappcore.core.storage

/**
 * Interface expect/actual para almacenamiento seguro multiplataforma.
 *
 * Implementaciones:
 * - Android: EncryptedSharedPreferences
 * - iOS: Keychain
 * - Web: LocalStorage cifrado (futuro)
 */
expect fun createSecureStorage(): SecureStorage

interface SecureStorage{
    /**
     * Guarda un valor de forma segura.
     *
     * @param key Clave del dato
     * @param value Valor a guardar
     */
    suspend fun save(key: String, value: String)

    /**
     * Obtiene un valor guardado.
     *
     * @param key Clave del dato
     * @return Valor guardado o null si no existe
     */
    suspend fun get(key: String): String?

    /**
     * Elimina un valor guardado.
     *
     * @param key Clave del dato a eliminar
     */
    suspend fun remove(key: String)

    /**
     * Limpia todos los datos guardados.
     */
    suspend fun clear()
}