# 📱 Super App Core - Plan de Implementación

## 📋 Información del Proyecto

**Versión del Plan:** 1.1  
**Fecha de Creación:** 11-marzo-2026  
**Última Actualización:** 14-marzo-2026  
**Estado:** 🟢 En Desarrollo Activo

---

## 🎯 Visión General

### Objetivo Principal
Crear una aplicación híbrida usando Kotlin Multiplatform (KMP) que integre módulos Flutter existentes mediante Method Channels, donde:
- **KMP** maneja la lógica de negocio compartida (networking, storage, sesión)
- **Compose (Android)** maneja la UI nativa
- **SwiftUI (iOS)** manejará la UI nativa (futuro)
- **Flutter Modules** se integran como pantallas completas que comparten secure storage

### Alcance Inicial
- ✅ Arquitectura KMP con Clean Architecture
- ✅ Integración de módulo Flutter Login (existente)
- ✅ Pantalla Home nativa con grid de módulos (estático por ahora)
- ✅ Navegación entre nativo y Flutter
- ✅ Gestión de sesión (implementar al final)
- ✅ Testing unitario desde el inicio
- ✅ Documentación completa del proyecto

### Fuera de Alcance (por ahora)
- ❌ Testing de integración
- ❌ Grid dinámico de módulos (se hará después)
- ❌ Otros módulos Flutter además de Login
- ❌ Implementación completa de iOS (solo configuración base)

---

## 🏗️ Decisiones Arquitectónicas

### 1. Estructura de Carpetas: Feature-First
**Decisión:** Usar estructura feature-first en lugar de layer-first  
**Razón:** Mejor escalabilidad cuando el proyecto crezca con múltiples módulos

```
composeApp/src/
├── commonMain/kotlin/chr/liverpool/superappcore/
│   ├── core/           # Código compartido base
│   │   ├── di/         # Inyección de dependencias
│   │   ├── network/    # HTTP client
│   │   ├── storage/    # Secure storage
│   │   ├── models/     # DTOs compartidos
│   │   └── utils/      # Utilidades
│   └── features/       # Features por dominio
│       ├── session/    # Gestión de sesión
│       ├── home/       # Pantalla principal
│       └── modules/    # Acceso a módulos
├── androidMain/        # Código específico Android
└── iosMain/            # Código específico iOS
```

### 2. Inyección de Dependencias: Koin
**Decisión:** Usar Koin en lugar de Dagger/Hilt  
**Razones:**
- Funciona nativamente con KMP
- DSL más simple y legible
- No requiere generación de código
- Mejor para enseñanza y documentación

### 3. Networking: Ktor Client
**Decisión:** Usar Ktor en lugar de Retrofit  
**Razones:**
- Soporte nativo KMP
- Coroutines first
- Cliente multiplataforma real

### 4. Storage: Expect/Actual Pattern
**Decisión:** Implementar SecureStorage con expect/actual  
**Android:** EncryptedSharedPreferences  
**iOS:** Keychain  
**Razón:** Los módulos Flutter deben poder leer el mismo storage

### 5. Navegación: Nativa por Plataforma
**Android:** Intents entre Activities (nativo + Flutter)  
**iOS:** SwiftUI NavigationStack (futuro)  
**Razón:** Cada plataforma maneja su propia navegación

### 6. Testing: Unitario desde el Inicio
**Decisión:** Implementar tests unitarios junto con cada componente  
**Herramientas:** Mockk, Turbine, Kotlin Test  
**Razón:** Aprender testing correctamente desde el principio

---

## 📦 Stack Tecnológico

### Lenguajes
- Kotlin 1.9.x (compatible con Flutter 3.32.4)
- Java (Android)
- Swift (iOS - futuro)
- Dart (Flutter modules)

### Frameworks y Librerías

#### KMP Core
- `Kotlin Multiplatform`: 1.9.x
- `Kotlinx Coroutines`: 1.7.x
- `Kotlinx Serialization`: 1.6.x

#### Networking
- `Ktor Client`: 2.3.x
  - Core
  - Android Engine
  - iOS Engine
  - Content Negotiation
  - Serialization

#### Storage
- `DataStore Preferences`: 1.1.x (KMP)
- `EncryptedSharedPreferences`: (Android)
- Keychain wrapper (iOS)

#### Inyección de Dependencias
- `Koin Core`: 4.0.x
- `Koin Android`: 4.0.x
- `Koin Compose`: 4.0.x

#### UI
- `Compose BOM`: 2024.x
- `Material3`: latest
- `Navigation Compose`: latest

#### Testing
- `Mockk`: 1.13.x
- `Turbine`: 1.0.x
- `Kotlin Test`: incluido en KMP
- `Coroutines Test`: 1.7.x

#### Flutter
- `Flutter SDK`: 3.32.4
- Method Channels para comunicación

---

## 📁 Estructura Detallada del Proyecto

```
superappcore/
├── composeApp/
│   ├── src/
│   │   ├── commonMain/kotlin/chr/liverpool/superappcore/
│   │   │   ├── core/
│   │   │   │   ├── di/
│   │   │   │   │   └── AppModule.kt           # Configuración Koin compartida
│   │   │   │   ├── network/
│   │   │   │   │   ├── ApiClient.kt           # Ktor client base
│   │   │   │   │   └── ApiConfig.kt           # URLs, timeouts
│   │   │   │   ├── storage/
│   │   │   │   │   ├── SecureStorage.kt       # Interface expect/actual
│   │   │   │   │   └── PreferencesManager.kt  # DataStore wrapper
│   │   │   │   ├── models/
│   │   │   │   │   ├── Result.kt              # Sealed class para respuestas
│   │   │   │   │   └── NetworkError.kt        # Errores de red
│   │   │   │   └── utils/
│   │   │   │       └── Logger.kt              # Logging multiplataforma
│   │   │   │
│   │   │   └── features/
│   │   │       ├── session/
│   │   │       │   ├── domain/
│   │   │       │   │   ├── models/
│   │   │       │   │   │   ├── Session.kt
│   │   │       │   │   │   └── User.kt
│   │   │       │   │   ├── repository/
│   │   │       │   │   │   └── SessionRepository.kt
│   │   │       │   │   └── usecases/
│   │   │       │   │       ├── SaveSessionUseCase.kt
│   │   │       │   │       ├── CheckSessionUseCase.kt
│   │   │       │   │       ├── GetModuleTokenUseCase.kt
│   │   │       │   │       └── ClearSessionUseCase.kt
│   │   │       │   └── data/
│   │   │       │       └── SessionRepositoryImpl.kt
│   │   │       │
│   │   │       ├── home/
│   │   │       │   └── domain/
│   │   │       │       └── models/
│   │   │       │           └── FlutterModule.kt
│   │   │       │
│   │   │       └── modules/
│   │   │           └── domain/
│   │   │               └── models/
│   │   │                   └── ModuleToken.kt
│   │   │
│   │   ├── commonTest/kotlin/chr/liverpool/superappcore/
│   │   │   ├── core/
│   │   │   │   ├── network/
│   │   │   │   │   └── ApiClientTest.kt
│   │   │   │   └── models/
│   │   │   │       └── ResultTest.kt
│   │   │   └── features/
│   │   │       └── session/
│   │   │           └── usecases/
│   │   │               └── SaveSessionUseCaseTest.kt
│   │   │
│   │   ├── androidMain/kotlin/chr/liverpool/superappcore/
│   │   │   ├── SuperAppCoreApplication.kt     # Application custom
│   │   │   ├── MainActivity.kt                # Entry point
│   │   │   ├── core/
│   │   │   │   ├── di/
│   │   │   │   │   └── AndroidModule.kt       # DI específico Android
│   │   │   │   └── storage/
│   │   │   │       └── AndroidSecureStorage.kt
│   │   │   │
│   │   │   ├── flutter/
│   │   │   │   ├── FlutterEngineManager.kt    # Singleton para engine cache
│   │   │   │   ├── LoginFlutterActivity.kt    # Activity del módulo login
│   │   │   │   └── ModuleFlutterActivity.kt   # Activity genérica
│   │   │   │
│   │   │   └── features/
│   │   │       ├── splash/
│   │   │       │   └── SplashScreen.kt
│   │   │       └── home/
│   │   │           ├── HomeScreen.kt
│   │   │           ├── HomeViewModel.kt
│   │   │           └── components/
│   │   │               └── BottomNavigationBar.kt
│   │   │
│   │   └── iosMain/kotlin/chr/liverpool/superappcore/
│   │       ├── core/
│   │       │   ├── di/
│   │       │   │   └── IOSKoinHelper.kt       # Helper para inicializar Koin
│   │       │   └── storage/
│   │       │       └── IOSSecureStorage.kt
│   │       └── MainViewController.kt          # Entry point iOS
│   │
│   └── build.gradle.kts
│
├── docs/
│   ├── ARCHITECTURE.md                        # Explicación de Clean Architecture
│   ├── FLUTTER_INTEGRATION.md                 # Guía de integración Flutter
│   ├── SETUP.md                               # Setup inicial del proyecto
│   └── KOIN_GUIDE.md                          # Tutorial de Koin
│
├── gradle/
│   └── libs.versions.toml
│
└── PROJECT_PLAN.md                            # Este archivo
```

---

## 🚀 Steps de Implementación

### ✅ Step 1: Estructura de Carpetas + Documentación Base [COMPLETADO]

**Objetivo:** Crear la estructura completa de carpetas y documentos base

**Estado:** ✅ COMPLETADO (14-marzo-2026)

**Tareas:**
- [x] Crear estructura de carpetas en `commonMain/`
  - [x] `core/di/`
  - [x] `core/network/`
  - [x] `core/storage/`
  - [x] `core/models/`
  - [x] `core/utils/`
  - [x] `features/session/domain/models/`
  - [x] `features/session/domain/repository/`
  - [x] `features/session/domain/usecases/`
  - [x] `features/session/data/`
  - [x] `features/home/domain/models/`
  - [x] `features/modules/domain/models/`

- [x] Crear estructura en `androidMain/`
  - [x] `core/di/`
  - [x] `core/storage/`
  - [x] `flutter/`
  - [x] `features/splash/`
  - [x] `features/home/`
  - [x] `features/home/components/`

- [x] Crear estructura en `iosMain/`
  - [x] `core/di/`
  - [x] `core/storage/`

- [x] Crear carpeta `commonTest/` con estructura espejo
  - [x] `core/network/`
  - [x] `core/models/`
  - [x] `features/session/usecases/`

- [x] Crear carpeta `docs/` en raíz con archivos:
  - [x] `ARCHITECTURE.md` - Explicación de Clean Architecture y capas (completo con ejemplos)
  - [x] `FLUTTER_INTEGRATION.md` - Cómo agregar AAR y configurar Method Channels (completo)
  - [x] `SETUP.md` - Instrucciones de setup inicial (completo)
  - [x] `KOIN_GUIDE.md` - Tutorial de Koin con ejemplos (completo y detallado)

**Entregables:**
- ✅ Estructura completa de carpetas creada
- ✅ 4 archivos de documentación con contenido completo y detallado

**Criterios de Aceptación:**
- ✅ Todas las carpetas existen y están correctamente organizadas
- ✅ Cada documento tiene contenido completo con ejemplos y explicaciones

---

### ✅ Step 2: Configurar Dependencias [COMPLETADO]

**Objetivo:** Configurar todas las dependencias necesarias en Gradle

**Estado:** ✅ COMPLETADO (14-marzo-2026)

**Tareas:**
- [x] Actualizar `gradle/libs.versions.toml`:
  - [x] Agregar versiones de Koin (4.0.1 / 4.0.1 para compose)
  - [x] Agregar versiones de Ktor (3.0.3)
  - [x] Agregar versiones de Kotlinx Serialization (1.8.0)
  - [x] Agregar versiones de Kotlinx Coroutines (1.10.1)
  - [x] Agregar versiones de Kotlinx DateTime (0.6.2)
  - [x] Agregar versiones de AndroidX Security (1.1.0-alpha06)
  - [x] Agregar versiones de Mockk (1.13.13)
  - [x] Agregar versiones de Turbine (1.2.0)
  - [x] Agregar versiones de Coroutines Test (1.10.1)

- [x] Actualizar `composeApp/build.gradle.kts`:
  - [x] Agregar plugin `kotlinx-serialization`
  - [x] Configurar targets iOS (iosX64, iosArm64, iosSimulatorArm64)
  - [x] Configurar binaries framework para iOS
  - [x] Configurar `sourceSets`:
    - [x] `commonMain` con dependencias compartidas (Koin, Ktor, Kotlinx)
    - [x] `androidMain` con dependencias Android (Koin Android, Security, etc.)
    - [x] `iosMain` con dependencias iOS (Ktor Darwin)
    - [x] `commonTest` con dependencias de testing (Mockk, Turbine, Coroutines Test)
    - [x] `androidUnitTest` con dependencias de testing Android

**Entregables:**
- ✅ `libs.versions.toml` actualizado con todas las versiones organizadas por sección
- ✅ `build.gradle.kts` configurado con sourceSets y dependencias completas
- ✅ Proyecto sincroniza correctamente

**Criterios de Aceptación:**
- ✅ Gradle sync ejecuta sin errores críticos (solo warnings menores de versiones)
- ✅ Todas las dependencias se resuelven correctamente
- ✅ Los sourceSets están correctamente configurados para Android, iOS y tests

**Notas:**
- Se detectaron warnings sobre versiones más recientes disponibles (se actualizarán más adelante si es necesario)
- Configuración de iOS framework lista para exportación vía SPM

---

### 🔄 Step 3: Capa Core Compartida + Tests [EN PROGRESO]

**Objetivo:** Implementar los componentes base compartidos en KMP con sus tests

**Estado:** 🟡 PENDIENTE - Siguiente paso a ejecutar

**Tareas:**
- [ ] Crear `core/models/Result.kt`:
  - [ ] Sealed class con `Success`, `Error`, `Loading`
  - [ ] Extension functions útiles (`map`, `getOrNull`, etc.)
  - [ ] KDoc completo explicando uso

- [ ] Crear `core/models/AppError.kt`:
  - [ ] Sealed class con errores comunes (Network, Storage, Validation, Auth, Unknown)
  - [ ] Función para mapear excepciones a errores
  - [ ] KDoc completo

- [ ] Crear `core/utils/Constants.kt`:
  - [ ] Object con constantes globales (URLs, keys, timeouts, etc.)
  - [ ] Organizadas por sección
  - [ ] KDoc explicando uso

- [ ] Crear `core/utils/Extensions.kt`:
  - [ ] Extension functions para String (validaciones)
  - [ ] Extension functions para Flow (asResult, filterSuccess)
  - [ ] Extension functions para Result (combineResults)
  - [ ] Helpers de validación
  - [ ] KDoc completo

- [ ] Crear `core/network/ApiClient.kt`:
  - [ ] Configurar HttpClient de Ktor
  - [ ] Instalar ContentNegotiation con Json
  - [ ] Configurar timeouts y logging
  - [ ] Funciones extension para GET, POST, PUT, DELETE
  - [ ] Manejo de errores con `Result`

- [ ] Crear `core/network/ApiConfig.kt`:
  - [ ] Object con URLs base
  - [ ] Timeouts configurables
  - [ ] Headers comunes

- [ ] Crear `core/di/AppModule.kt`:
  - [ ] Módulo Koin con `module { }`
  - [ ] Proveer `ApiClient` como singleton
  - [ ] Proveer `SecureStorage` con expect/actual
  - [ ] Comentarios explicativos de cada binding

- [ ] Crear tests en `commonTest/`:
  - [ ] `ResultTest.kt` - Probar todas las funciones de Result
  - [ ] `NetworkErrorTest.kt` - Probar mapeo de excepciones
  - [ ] `ApiClientTest.kt` - Mock de respuestas HTTP

**Entregables:**
- 7 archivos de producción con KDoc completo
- 3 archivos de test documentados
- Todos los tests pasan

**Criterios de Aceptación:**
- `./gradlew :composeApp:testDebugUnitTest` pasa
- Cobertura de tests > 80% en capa core
- KDoc generado sin warnings

---

### ✅ Step 4: Application Custom + Inicialización Koin

**Objetivo:** Configurar la inicialización de Koin en Android e iOS

**Tareas Android:**
- [ ] Crear `androidMain/SuperAppCoreApplication.kt`:
  - [ ] Extender `Application`
  - [ ] Sobrescribir `onCreate()`
  - [ ] Inicializar Koin con `startKoin { }`
  - [ ] Cargar `AppModule` y `AndroidModule`
  - [ ] Configurar logging de Koin (solo en debug)
  - [ ] Comentarios explicativos

- [ ] Crear `androidMain/core/di/AndroidModule.kt`:
  - [ ] Módulo Koin para dependencias específicas Android
  - [ ] Proveer Context de la aplicación
  - [ ] Proveer implementación actual de `SecureStorage`

- [ ] Crear `androidMain/core/storage/AndroidSecureStorage.kt`:
  - [ ] Implementar `actual class AndroidSecureStorage`
  - [ ] Usar `EncryptedSharedPreferences`
  - [ ] Implementar métodos de la interface
  - [ ] Manejo de errores

- [ ] Actualizar `AndroidManifest.xml`:
  - [ ] Agregar atributo `android:name=".SuperAppCoreApplication"`
  - [ ] Verificar permisos necesarios

**Tareas iOS:**
- [ ] Crear `iosMain/core/di/IOSKoinHelper.kt`:
  - [ ] Función `initKoin()` para ser llamada desde Swift
  - [ ] Cargar `AppModule` y módulos iOS
  - [ ] Retornar instancia de Koin

- [ ] Crear `iosMain/core/storage/IOSSecureStorage.kt`:
  - [ ] Implementar `actual class IOSSecureStorage`
  - [ ] Usar wrapper de Keychain (puede ser básico por ahora)
  - [ ] Implementar métodos de la interface

**Entregables:**
- Application custom funcionando en Android
- Helper de Koin para iOS
- Implementaciones actual de SecureStorage en ambas plataformas

**Criterios de Aceptación:**
- App Android inicia sin crashes
- Koin se inicializa correctamente
- `SecureStorage` funciona en Android
- Framework iOS se exporta correctamente con `./gradlew linkDebugFrameworkIosSimulatorArm64`

---

### ✅ Step 5: Feature Home Placeholder + Tests

**Objetivo:** Crear la pantalla Home nativa con ViewModel y navegación básica

**Tareas:**
- [ ] Crear modelos en `commonMain/features/home/domain/models/`:
  - [ ] `FlutterModule.kt` (id, name, entryPoint, icon?)
  - [ ] KDoc explicando campos

- [ ] Crear `androidMain/features/home/HomeViewModel.kt`:
  - [ ] Extender `ViewModel`
  - [ ] Inyección de dependencias con Koin
  - [ ] StateFlow con UI state (lista de módulos hardcodeada)
  - [ ] Función `onModuleClick(moduleId)`
  - [ ] Función `onLogoutClick()`
  - [ ] KDoc explicando responsabilidades

- [ ] Crear `androidMain/features/home/HomeScreen.kt`:
  - [ ] Composable function con ViewModel inyectado
  - [ ] Scaffold con TopBar y BottomNavigationBar
  - [ ] Contenido: `Column` con `Text` placeholder:
    ```
    "Home - Grid de Módulos"
    "(Pendiente diseño visual)"
    "Por ahora: lista temporal de módulos"
    ```
  - [ ] LazyColumn simple listando módulos hardcodeados
  - [ ] Click en módulo llama `viewModel.onModuleClick()`

- [ ] Crear `androidMain/features/home/components/BottomNavigationBar.kt`:
  - [ ] Composable con NavigationBar de Material3
  - [ ] 3 items:
    1. Home (icon: Home)
    2. Dummy 1 (icon: Star)
    3. Salir (icon: ExitToApp)
  - [ ] Click en "Salir" llama callback `onLogoutClick`
  - [ ] Items 1 y 2 no hacen nada por ahora

- [ ] Crear tests en `androidTest/` o `test/`:
  - [ ] `HomeViewModelTest.kt`:
    - [ ] Probar estado inicial
    - [ ] Probar `onModuleClick` emite evento
    - [ ] Probar `onLogoutClick` emite evento
    - [ ] Usar Turbine para StateFlow

**Entregables:**
- HomeScreen navegable con UI placeholder
- ViewModel con lógica básica
- BottomNavigationBar funcional
- Tests del ViewModel pasando

**Criterios de Aceptación:**
- HomeScreen se renderiza correctamente
- BottomNavigationBar muestra 3 items
- Tests del ViewModel pasan
- No hay crashes al navegar

---

### ✅ Step 6: Integración Flutter Login + Documentación

**Objetivo:** Integrar el módulo Flutter de login con comunicación via Method Channels

**Tareas:**
- [ ] Crear `androidMain/flutter/FlutterEngineManager.kt`:
  - [ ] Object singleton
  - [ ] Propiedad `engine: FlutterEngine?`
  - [ ] Función `getEngine(context): FlutterEngine` (lazy init con cache)
  - [ ] Función `destroyEngine()` para cleanup
  - [ ] KDoc explicando el patrón singleton y por qué

- [ ] Crear `androidMain/flutter/LoginFlutterActivity.kt`:
  - [ ] Extender `FlutterActivity`
  - [ ] Sobrescribir `provideFlutterEngine()` usando `FlutterEngineManager`
  - [ ] Configurar `MethodChannel` con nombre placeholder: `"com.superapp/login"`
  - [ ] Listener para método `"onLoginSuccess"`:
    - [ ] Recibir Map con keys: `jwt`, `email`, `password`
    - [ ] Por ahora: Log de los datos + cerrar Activity con resultado OK
    - [ ] TODO: Guardar en repository (se hará en Step 8)
  - [ ] Listener para método `"onLoginError"`:
    - [ ] Recibir error message
    - [ ] Log del error (Flutter maneja UI del error)
  - [ ] KDoc explicando el contrato de comunicación

- [ ] Actualizar `AndroidManifest.xml`:
  - [ ] Agregar `<activity android:name=".flutter.LoginFlutterActivity">`
  - [ ] Configurar `launchMode`, `theme`, etc.

- [ ] Crear `docs/FLUTTER_INTEGRATION.md`:
  - [ ] Sección: "Cómo generar el AAR del módulo Flutter"
    - [ ] Comando: `flutter build aar`
    - [ ] Dónde se genera
    - [ ] Cómo agregarlo al proyecto Android
  - [ ] Sección: "Estructura de Method Channels"
    - [ ] Explicar qué es un MethodChannel
    - [ ] Contrato actual del canal de Login
    - [ ] Ejemplo de código Dart (placeholder hasta que lo compartas)
  - [ ] Sección: "Troubleshooting"
    - [ ] Errores comunes y soluciones

**Entregables:**
- `FlutterEngineManager` funcionando
- `LoginFlutterActivity` con MethodChannel configurado
- `FLUTTER_INTEGRATION.md` con guía completa
- AndroidManifest actualizado

**Criterios de Aceptación:**
- LoginFlutterActivity se abre sin crashes
- MethodChannel se registra correctamente
- Documentación clara y completa
- Logs muestran comunicación (cuando se implemente el lado Dart)

---

### ✅ Step 7: Flujo de Navegación Android

**Objetivo:** Conectar todas las pantallas con navegación completa

**Tareas:**
- [ ] Crear `androidMain/features/splash/SplashScreen.kt`:
  - [ ] Composable simple con logo/nombre de la app
  - [ ] LaunchedEffect que espera 2 segundos
  - [ ] Después navega a `LoginFlutterActivity`
  - [ ] TODO: En Step 8 verificará sesión activa

- [ ] Actualizar `MainActivity.kt`:
  - [ ] `setContent` con `SplashScreen()`
  - [ ] Configurar callback para navegación a Login:
    ```kotlin
    onNavigateToLogin = {
        startActivity(Intent(this, LoginFlutterActivity::class.java))
        finish()
    }
    ```

- [ ] Actualizar `LoginFlutterActivity.kt`:
  - [ ] Al recibir callback exitoso:
    ```kotlin
    val intent = Intent(this, MainActivity::class.java)
    intent.putExtra("DESTINATION", "HOME")
    intent.putExtra("JWT", jwt)
    intent.putExtra("EMAIL", email)
    startActivity(intent)
    finish()
    ```

- [ ] Actualizar `MainActivity.kt` para manejar extras:
  - [ ] Leer extra `"DESTINATION"`
  - [ ] Si es `"HOME"`, mostrar `HomeScreen` en lugar de `SplashScreen`
  - [ ] Pasar datos temporalmente via ViewModel (se refinará en Step 8)

- [ ] En `HomeScreen.kt`:
  - [ ] Implementar `onModuleClick`:
    ```kotlin
    val intent = Intent(context, ModuleFlutterActivity::class.java)
    intent.putExtra("MODULE_ID", moduleId)
    context.startActivity(intent)
    ```
  - [ ] Implementar `onLogoutClick`:
    ```kotlin
    // Por ahora: solo navegar a LoginFlutterActivity
    val intent = Intent(context, LoginFlutterActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    context.startActivity(intent)
    ```

**Entregables:**
- SplashScreen navegando a Login
- Login navegando a Home al ser exitoso
- Home navegando a módulos (placeholder por ahora)
- Logout navegando de vuelta a Login

**Criterios de Aceptación:**
- Flujo completo funciona sin crashes
- Navegación hacia atrás manejada correctamente
- Intent flags correctos para evitar loops

---

### ✅ Step 8: Feature Sesión (FINAL) + Tests

**Objetivo:** Implementar la gestión completa de sesión con persistencia y validación

**Tareas en `commonMain/`:**
- [ ] Crear `features/session/domain/models/Session.kt`:
  - [ ] Data class con: `jwt`, `userId`, `email`
  - [ ] Función `isValid(): Boolean` (check si jwt no expiró)
  - [ ] KDoc explicando campos

- [ ] Crear `features/session/domain/models/User.kt`:
  - [ ] Data class con: `id`, `email`
  - [ ] KDoc

- [ ] Crear `features/session/domain/repository/SessionRepository.kt`:
  - [ ] Interface con:
    - [ ] `suspend fun saveSession(session: Session): Result<Unit>`
    - [ ] `suspend fun getSession(): Result<Session?>`
    - [ ] `suspend fun clearSession(): Result<Unit>`
    - [ ] `fun isSessionActive(): Flow<Boolean>`
  - [ ] KDoc explicando cada método

- [ ] Crear `features/session/data/SessionRepositoryImpl.kt`:
  - [ ] Implementar interface
  - [ ] Usar `SecureStorage` para persistir
  - [ ] Serializar Session a JSON con Kotlinx Serialization
  - [ ] Implementar isSessionActive con Flow

- [ ] Crear UseCases en `features/session/domain/usecases/`:
  - [ ] `SaveSessionUseCase.kt`:
    - [ ] Recibir SessionRepository
    - [ ] Función `operator fun invoke(session: Session): Result<Unit>`
    - [ ] Validar datos antes de guardar
  - [ ] `CheckSessionUseCase.kt`:
    - [ ] Recibir SessionRepository
    - [ ] Retornar `Flow<Boolean>`
  - [ ] `GetModuleTokenUseCase.kt`:
    - [ ] Recibir ApiClient y SessionRepository
    - [ ] Función `suspend operator fun invoke(moduleId: String): Result<ModuleToken>`
    - [ ] Hacer request al endpoint (placeholder por ahora)
    - [ ] Guardar token en storage
  - [ ] `ClearSessionUseCase.kt`:
    - [ ] Recibir SessionRepository
    - [ ] Limpiar sesión y tokens de módulos

- [ ] Actualizar `core/di/AppModule.kt`:
  - [ ] Agregar bindings para:
    - [ ] `SessionRepository` como singleton
    - [ ] Todos los UseCases

**Tareas en `androidMain/`:**
- [ ] Crear SplashViewModel:
  - [ ] Inyectar `CheckSessionUseCase`
  - [ ] StateFlow con `isSessionActive`
  - [ ] Decidir navegación: Login o Home

- [ ] Actualizar `SplashScreen.kt`:
  - [ ] Usar ViewModel
  - [ ] Observar `isSessionActive`
  - [ ] Navegar según resultado

- [ ] Actualizar `LoginFlutterActivity.kt`:
  - [ ] Inyectar `SaveSessionUseCase` con Koin
  - [ ] Al recibir callback exitoso:
    ```kotlin
    val session = Session(jwt = jwt, userId = extractUserId(jwt), email = email)
    viewModel.saveSession(session)
    // Navegar a Home
    ```

- [ ] Actualizar `HomeViewModel.kt`:
  - [ ] Inyectar `GetModuleTokenUseCase`
  - [ ] En `onModuleClick`:
    ```kotlin
    viewModelScope.launch {
        val result = getModuleTokenUseCase(moduleId)
        // Emitir evento para navegar
    }
    ```
  - [ ] Inyectar `ClearSessionUseCase`
  - [ ] En `onLogoutClick`:
    ```kotlin
    viewModelScope.launch {
        clearSessionUseCase()
        // Emitir evento para navegar a Login
    }
    ```

**Tareas de Testing:**
- [ ] `commonTest/features/session/`:
  - [ ] `SaveSessionUseCaseTest.kt`
  - [ ] `CheckSessionUseCaseTest.kt`
  - [ ] `GetModuleTokenUseCaseTest.kt`
  - [ ] `ClearSessionUseCaseTest.kt`
  - [ ] `SessionRepositoryImplTest.kt` (con mock de SecureStorage)
- [ ] Todos con Given-When-Then y Turbine para Flows

**Entregables:**
- Feature de sesión completa y funcional
- Integración con SplashScreen, Login y Home
- Tests con 90%+ cobertura

**Criterios de Aceptación:**
- Splash valida sesión correctamente
- Login guarda sesión y navega a Home
- Home obtiene token de módulo antes de abrir
- Logout limpia sesión y vuelve a Login
- Todos los tests pasan

---

## 📊 Flujo de Navegación Completo

```
┌─────────────┐
│   Splash    │ (Nativo - Compose)
│  Screen     │
└──────┬──────┘
│
├─(No hay sesión)────────────────┐
│                                 │
├─(Hay sesión válida)─────┐      │
│                          │      │
▼                          ▼      ▼
┌─────────────┐           ┌─────────────┐
│    Home     │◄──────────│   Login     │ (Flutter Module)
│   Screen    │  Success  │  Flutter    │
│  (Nativo)   │           │   Activity  │
└──────┬──────┘           └─────────────┘
│
├─(Toca módulo)────────────┐
│                           │
├─(Logout)─────────────────┼────────┐
│                           │        │
▼                           ▼        │
┌─────────────┐           ┌─────────────┐  │
│   Módulo    │           │   Obtener   │  │
│   Flutter   │           │  JWT para   │  │
│   Activity  │◄──────────│   Módulo    │  │
└─────────────┘           └─────────────┘  │
│
▼(Volver a Login)
```

---

## 🎓 Acuerdos y Consideraciones Técnicas

### Integración Flutter
1. **AAR ya generado**: El usuario ya tiene el AAR del engine de Flutter 3.32.4
2. **Entry points**: Se identificarán módulos por entry points (no por routes ni channels)
3. **Method Channel del Login**:
   - Nombre: `com.superapp/login` (placeholder, se actualizará)
   - Método success: `onLoginSuccess`
   - Payload: `{ jwt: String, email: String, password: String }`
   - Flutter maneja sus propios errores de UI

### Secure Storage
1. **Compartido**: Los módulos Flutter deben poder leer tokens guardados por KMP
2. **Android**: `EncryptedSharedPreferences` con mismo alias
3. **iOS**: Keychain con mismo access group (a configurar)
4. **Keys**:
   - `SESSION_JWT`: Token principal de sesión
   - `SESSION_USER_ID`: ID del usuario
   - `SESSION_EMAIL`: Email del usuario
   - `MODULE_TOKEN_{moduleId}`: JWT específico por módulo

### Koin - Inyección de Dependencias
1. **Inicialización**: En `Application.onCreate()` para Android
2. **Módulos**:
   - `AppModule` (común): ApiClient, Storage, Repository, UseCases
   - `AndroidModule`: Context, implementaciones actual
   - `IOSModule`: Implementaciones actual para iOS
3. **Scopes**: Singletons para repositorios, Factory para UseCases

### Testing
1. **Solo unitario por ahora**: Cada UseCase, Repository, ViewModel
2. **Herramientas**: Mockk para mocks, Turbine para Flows
3. **Estructura**: Given-When-Then con comentarios
4. **Cobertura objetivo**: 80%+ en core, 90%+ en usecases

### Navegación
1. **Android**: Intents entre Activities
2. **Flags importantes**:
   - Login exitoso → Home: `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`
   - Logout: `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`
3. **Extras**: Pasar datos mínimos, usar repository para lo demás

### Documentación
1. **KDoc**: Todas las clases públicas, funciones y propiedades
2. **Comentarios inline**: Para lógica compleja
3. **README por feature**: Explicar propósito de cada carpeta
4. **Guías en docs/**: Arquitectura, Flutter, Setup, Koin

---

## ❓ Preguntas Pendientes para Definir

### Flutter Module
- [ ] ¿Cuál es el nombre exacto del MethodChannel del módulo Login?
- [ ] ¿Cuál es el formato exacto del Map que envía Flutter en `onLoginSuccess`?
- [ ] ¿Cómo se identifican los entry points de cada módulo?
- [ ] ¿Hay algún módulo además de Login que necesitemos considerar ya?

### API Endpoints
- [ ] ¿Cuál es el endpoint para obtener JWT de módulo? (Step 8)
- [ ] ¿Qué payload requiere ese endpoint?
- [ ] ¿Base URL del backend? (para `ApiConfig.kt`)

### Diseño UI
- [ ] ¿Cuándo estará listo el diseño visual del Home con el grid?
- [ ] ¿Los módulos tendrán íconos? ¿De dónde vendrán? (assets, URL, etc.)
- [ ] ¿Cuántos módulos hay aproximadamente para el grid?

### iOS
- [ ] ¿Cómo se llama el proyecto iOS que importará el framework KMP?
- [ ] ¿Qué versión mínima de iOS soportar?

---

## 📈 Checklist de Progreso General

### Fase 1: Fundación (Steps 1-3)
- [x] Step 1: Estructura + Docs Base ✅ COMPLETADO
- [x] Step 2: Dependencias ✅ COMPLETADO
- [ ] Step 3: Core + Tests 🟡 EN PROGRESO

### Fase 2: Configuración (Steps 4-5)
- [ ] Step 4: Application + Koin
- [ ] Step 5: Home Placeholder

### Fase 3: Integración Flutter (Steps 6-7)
- [ ] Step 6: Flutter Login + Docs
- [ ] Step 7: Navegación Completa

### Fase 4: Sesión (Step 8)
- [ ] Step 8: Feature Sesión + Tests Finales

### Fase 5: Refinamiento (Post-Plan)
- [ ] Implementar diseño real de HomeScreen con grid
- [ ] Agregar más módulos Flutter
- [ ] Implementar iOS nativo (SwiftUI)
- [ ] Grid dinámico según perfil de usuario
- [ ] Tests de integración

---

## 📝 Notas Importantes

### Para el Desarrollador
- Este plan es iterativo y puede ajustarse según aprendizajes
- Cada step se debe completar 100% antes de avanzar al siguiente
- Los tests son obligatorios, no opcionales
- La documentación debe actualizarse junto con el código

### Para el Instructor (GitHub Copilot)
- Explicar conceptos de Koin cuando se implementen
- Justificar decisiones arquitectónicas
- Mostrar mejores prácticas de Kotlin/KMP
- Revisar tests y sugerir casos adicionales

### Convenciones de Código
- Nombres en inglés (código)
- Comentarios en español (documentación)
- KDoc en español para claridad
- Usar `suspend` para operaciones async
- Preferir `Flow` sobre `LiveData`
- Usar sealed classes para estados y resultados

---

## 🔄 Historial de Cambios

| Fecha | Versión | Cambios |
|-------|---------|---------|
| 2025-03-11 | 1.0 | Plan inicial creado |
| 2025-03-14 | 1.1 | Actualizado progreso: Step 1 y Step 2 completados. Aclaración sobre uso de iosMain. |

---

**Estado Actual:** 🟢 En Desarrollo Activo - Steps 1 y 2 completados

**Próximo Paso:** Ejecutar Step 3 - Crear archivos base core (Result.kt, AppError.kt, Constants.kt, Extensions.kt)

**Última Actualización:** 14-marzo-2026
