package chr.liverpool.superappcore.core.utils

/**
 * Constantes globales del proyecto.
 */
object Constants {

    /**
     * Keys para SecureStorage.
     *
     * Estas keys son compatibles con el módulo Flutter de login.
     */
    object StorageKeys {
        const val JWT_LOGIN = "jwt_login"
        const val USER_EMAIL = "user_email"
        const val USER_PASSWORD = "user_password" // Temporal para POC

        /**
         * Genera la key para el token de un módulo específico.
         */
        fun moduleToken(moduleName: String) = "module_token_$moduleName"
    }

    /**
     * Configuración de red (placeholder).
     */
    object Network {
        const val BASE_URL = "https://api.example.com" // TODO: Actualizar con URL real
        const val TIMEOUT_MS = 30_000L
    }
}