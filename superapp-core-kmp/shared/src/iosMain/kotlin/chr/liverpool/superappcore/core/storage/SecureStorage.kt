package chr.liverpool.superappcore.core.storage

actual fun createSecureStorage(): SecureStorage {
    return IOSSecureStorage()
}

private class IOSSecureStorage : SecureStorage {

    override suspend fun save(key: String, value: String) {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    override suspend fun get(key: String): String? {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    override suspend fun remove(key: String) {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }

    override suspend fun clear() {
        throw NotImplementedError("iOS SecureStorage not implemented yet (POC is Android-only)")
    }
}