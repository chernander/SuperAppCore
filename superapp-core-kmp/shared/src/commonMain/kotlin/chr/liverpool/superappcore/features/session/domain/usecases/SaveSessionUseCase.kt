package chr.liverpool.superappcore.features.session.domain.usecases

import chr.liverpool.superappcore.core.storage.SecureStorage
import chr.liverpool.superappcore.core.utils.Constants

/**
 * Use Case para guardar datos de sesión.
 *
 * Este es un UseCase básico para el POC.
 * En la Fase 2 se mejorará con validación, Result<T>, etc.
 */
class SaveSessionUseCase(
    private val secureStorage: SecureStorage
) {
    /**
     * Guarda los datos de sesión en storage seguro.
     *
     * @param jwt Token de autenticación
     * @param email Email del usuario
     * @param password Contraseña (temporal, solo para POC)
     */
    suspend operator fun invoke(
        jwt: String,
        email: String,
        password: String
    ) {
        // Guardar cada dato con su key correspondiente
        secureStorage.save(Constants.StorageKeys.SESSION_JWT, jwt)
        secureStorage.save(Constants.StorageKeys.SESSION_EMAIL, email)
        secureStorage.save(Constants.StorageKeys.SESSION_PASSWORD, password)
    }
}