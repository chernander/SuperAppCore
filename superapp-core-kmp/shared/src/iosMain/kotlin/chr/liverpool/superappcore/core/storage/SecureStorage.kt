package chr.liverpool.superappcore.core.storage

/**
 * Implementación stub de SecureStorage para iOS.
 *
 * TODO (Fase 2): Implementar con Keychain.
 */
actual class SecureStorage {

    actual suspend fun save(key: String, value: String) {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    actual suspend fun get(key: String): String? {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    actual suspend fun remove(key: String) {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    actual suspend fun clear() {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }
}