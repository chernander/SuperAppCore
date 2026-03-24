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
        const val SESSION_JWT = "SESSION_JWT"
        const val SESSION_EMAIL = "SESSION_EMAIL"
        const val SESSION_PASSWORD = "SESSION_PASSWORD" // Temporal para POC
        const val SESSION_USER_ID = "SESSION_USER_ID"

        /**
         * Genera la key para el token de un módulo específico.
         */
        fun moduleToken(moduleId: String) = "MODULE_TOKEN_$moduleId"
    }

    /**
     * Configuración de red (placeholder).
     */
    object Network {
        const val BASE_URL = "https://api.example.com" // TODO: Actualizar con URL real
        const val TIMEOUT_MS = 30_000L
    }
}