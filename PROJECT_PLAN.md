# 📱 Super App Core - Plan de Implementación

## 📋 Información del Proyecto

**Versión del Plan:** 2.0  
**Fecha de Creación:** 11-marzo-2026  
**Última Actualización:** 16-marzo-2026  
**Estado:** 🟢 En Desarrollo Activo

---

## 🎯 Visión General

### Objetivo Principal
Migrar progresivamente una aplicación Flutter existente hacia una arquitectura híbrida basada en **Kotlin Multiplatform (KMP)**, manteniendo la modularidad actual mediante:

- **KMP (SuperAppCore)**: Lógica de negocio compartida (domain + data) para Android, iOS y Web
- **UI Nativa por plataforma**: Compose (Android), SwiftUI (iOS), React/Next.js (Web)
- **Módulos independientes**: Cada módulo (login, pagos, etc.) vive en su propio repositorio
- **Bridge temporal con Flutter**: Integración de módulos Flutter existentes vía Method Channels durante la migración
- **Secure Storage compartido**: Tokens accesibles tanto desde KMP como desde módulos Flutter

### Contexto del Proyecto
**Situación actual (Flutter):**
- Super App monolítica en Flutter con módulos separados (paquetes Flutter)
- Cada módulo: Clean Architecture + Feature First + Riverpod
- Módulos independientes: login, pagos, transferencias, etc.
- Comunicación vía Secure Storage (tokens compartidos)

**Objetivo de migración:**
- Core KMP exporta lógica (AAR/XCFramework/JS) → consumido por UIs nativas
- Módulos se migran progresivamente: Flutter → KMP core + UIs nativas
- Super App solo maneja Home, navegación y gestión de sesión global

### Alcance de este Repositorio (SuperAppCore)
✅ **Incluye:**
- `superapp-core-kmp/`: Lógica compartida (domain + data + core infra)
- `superapp-compose/`: App Android nativa (Compose)
- `superapp-swiftui/`: Proyecto iOS nativo (SwiftUI)
- Bridge temporal para módulos Flutter (Method Channels)
- Gestión de sesión y Secure Storage compartido

❌ **NO incluye (viven en repos separados):**
- Módulos individuales (login, pagos, etc.) → cada uno su propio repo
- App Web → repo separado que consume `superapp-core.js`

### Fuera de Alcance (por ahora)
- ❌ Testing de integración
- ❌ Grid dinámico de módulos (hardcodeado inicialmente)
- ❌ Más de un módulo Flutter (solo Login para POC)
- ❌ Implementación completa de iOS (solo configuración base)

---

## 🏗️ Arquitectura del Proyecto

### Estructura de Repositorios

```
┌─────────────────────────────────────────────────────────────┐
│  Repo: SuperAppCore (este repo - monorepo)                 │
│                                                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  superapp-core-kmp/  (KMP - solo lógica)          │    │
│  │  ├── commonMain/  (domain + data + core)          │    │
│  │  ├── androidMain/ (actual implementations)        │    │
│  │  ├── iosMain/     (actual implementations)        │    │
│  │  └── jsMain/      (actual implementations)        │    │
│  └────────────────────────────────────────────────────┘    │
│                                                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  superapp-compose/  (UI Android - Compose)        │    │
│  │  └── app/                                         │    │
│  └────────────────────────────────────────────────────┘    │
│                                                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  superapp-swiftui/  (UI iOS - SwiftUI)           │    │
│  │  └── SuperApp.xcodeproj                          │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  Repo: login-module-kmp (separado)                         │
│  └── login-core-kmp/  (domain + data del login)           │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  Repo: superapp-web (separado)                             │
│  └── Consume superapp-core.js (lógica KMP compilada a JS) │
└─────────────────────────────────────────────────────────────┘
```

### Exports de SuperAppCore

**`superapp-core-kmp/` genera:**
- **Android:** `superapp-core.aar` → usado por `superapp-compose/`
- **iOS:** `SuperAppCore.xcframework` → usado por `superapp-swiftui/`
- **Web:** `superapp-core.js` → usado por `superapp-web` (repo separado)

---

## 🏗️ Decisiones Arquitectónicas

### 1. Monorepo con 3 Proyectos Independientes
**Decisión:** Un repositorio con 3 carpetas principales, cada una con su propia configuración

**Estructura:**
```
SuperAppCore/
├── superapp-core-kmp/      (Proyecto Gradle KMP)
├── superapp-compose/       (Proyecto Gradle Android)
└── superapp-swiftui/       (Proyecto Xcode)
```

**Razón:**
- Mantiene proyectos relacionados juntos
- Cada uno es independiente (tiene su propio `gradle/`, `settings.gradle.kts`, etc.)
- Fácil sincronización durante desarrollo
- Android consume KMP vía composite build o Maven local
- iOS consume KMP vía XCFramework

### 2. Estructura KMP: Feature-First
**Decisión:** Usar estructura feature-first en lugar de layer-first  
**Razón:** Escalabilidad cuando el proyecto crezca

```
superapp-core-kmp/src/
├── commonMain/
│   ├── core/              # Infraestructura compartida
│   │   ├── storage/       # SecureStorage (expect/actual)
│   │   ├── network/       # ApiClient (Ktor)
│   │   ├── models/        # Result, AppError
│   │   ├── utils/         # Constants, Extensions
│   │   └── di/            # Koin modules
│   └── features/          # Features por dominio
│       ├── session/       # Gestión de sesión global
│       │   ├── domain/
│       │   └── data/
│       └── home/          # Home (si tiene lógica)
│           └── domain/
├── androidMain/           # Solo actual implementations
├── iosMain/               # Solo actual implementations
└── jsMain/                # Solo actual implementations
```

### 3. Separación UI/Lógica
**Decisión:** Lógica en KMP, UI en proyectos nativos separados

**SuperAppCore KMP exporta:**
- Domain layer (UseCases, Repository interfaces, Models)
- Data layer (Repository implementations, API clients)
- Core infra (SecureStorage, networking)

**Apps nativas consumen:**
- `superapp-compose/`: UI Compose + ViewModels + consume AAR
- `superapp-swiftui/`: UI SwiftUI + ViewModels + consume XCFramework

### 4. Inyección de Dependencias: Koin
**Decisión:** Usar Koin en lugar de Dagger/Hilt  
**Razones:**
- Soporte nativo KMP
- DSL simple y legible
- Sin generación de código
- Mejor para aprendizaje

### 5. Networking: Ktor Client
**Decisión:** Usar Ktor en lugar de Retrofit  
**Razones:**
- Multiplataforma nativo
- Coroutines first
- Funciona en Android, iOS, JS

### 6. Storage: Expect/Actual Pattern
**Decisión:** `SecureStorage` con expect/actual  
**Android:** `EncryptedSharedPreferences`  
**iOS:** Keychain  
**Web:** `localStorage` cifrado (o backend session)

**Razón crítica:** Módulos Flutter deben poder leer los mismos tokens (mismo alias/keychain group)

### 7. Módulos Flutter (temporal)
**Decisión:** Integración vía Method Channels como bridge durante migración  
**Android:** `FlutterActivity` + `MethodChannel`  
**iOS:** `FlutterViewController` + `MethodChannel`

**Flujo:**
1. Usuario hace login en módulo Flutter
2. Flutter envía `{ jwt, email, password }` vía Method Channel
3. SuperAppCore guarda en SecureStorage (KMP)
4. Otros módulos leen tokens del mismo storage

### 8. Testing: Unitario desde el Inicio
**Decisión:** Tests obligatorios junto con cada componente  
**Herramientas:** Mockk, Turbine, Kotlin Test  
**Cobertura objetivo:** 80%+ en core, 90%+ en usecases

---

## 📦 Stack Tecnológico

### Lenguajes
- Kotlin 2.0.x (KMP)
- Kotlin (Android app)
- Swift (iOS app)
- Dart (Flutter modules - temporal)

### Frameworks y Librerías

#### KMP Core
- `Kotlin Multiplatform`: 2.0.x
- `Kotlinx Coroutines`: 1.10.x
- `Kotlinx Serialization`: 1.8.x

#### Networking
- `Ktor Client`: 3.0.x
  - Core
  - Android Engine
  - iOS Engine (Darwin)
  - JS Engine
  - Content Negotiation
  - Serialization

#### Storage
- `EncryptedSharedPreferences`: 1.1.x (Android)
- Keychain wrapper (iOS)
- `localStorage` (Web - futuro)

#### Inyección de Dependencias
- `Koin Core`: 4.0.x
- `Koin Android`: 4.0.x
- `Koin Compose`: 4.0.x

#### UI (Android App)
- `Compose Multiplatform`: 1.10.x
- `Material3`: latest
- `Navigation Compose`: latest
- `Lifecycle ViewModel Compose`: latest

#### Testing
- `Mockk`: 1.13.x
- `Turbine`: 1.2.x
- `Kotlin Test`: incluido en KMP
- `Coroutines Test`: 1.10.x

#### Flutter (temporal)
- `Flutter SDK`: 3.32.4
- Method Channels para comunicación nativo ↔ Flutter

---

## 📁 Estructura Detallada del Repositorio

```
SuperAppCore/  (repositorio monorepo)
│
├── superapp-core-kmp/                          # Proyecto 1: KMP (independiente)
│   ├── src/
│   │   ├── commonMain/kotlin/chr/liverpool/superappcore/
│   │   │   ├── core/
│   │   │   │   ├── storage/
│   │   │   │   │   └── SecureStorage.kt        # expect class
│   │   │   │   ├── network/
│   │   │   │   │   ├── ApiClient.kt
│   │   │   │   │   └── ApiConfig.kt
│   │   │   │   ├── models/
│   │   │   │   │   ├── Result.kt               # sealed class
│   │   │   │   │   └── AppError.kt             # sealed class
│   │   │   │   ├── utils/
│   │   │   │   │   ├── Constants.kt
│   │   │   │   │   └── Extensions.kt
│   │   │   │   └── di/
│   │   │   │       └── AppModule.kt            # Koin module
│   │   │   │
│   │   │   └── features/
│   │   │       └── session/
│   │   │           ├── domain/
│   │   │           │   ├── models/
│   │   │           │   │   ├── Session.kt
│   │   │           │   │   └── User.kt
│   │   │           │   ├── repository/
│   │   │           │   │   └── SessionRepository.kt
│   │   │           │   └── usecases/
│   │   │           │       ├── SaveSessionUseCase.kt
│   │   │           │       ├── GetSessionUseCase.kt
│   │   │           │       └── ClearSessionUseCase.kt
│   │   │           └── data/
│   │   │               └── SessionRepositoryImpl.kt
│   │   │
│   │   ├── commonTest/kotlin/chr/liverpool/superappcore/
│   │   │   ├── core/
│   │   │   │   ├── models/
│   │   │   │   │   └── ResultTest.kt
│   │   │   │   └── network/
│   │   │   │       └── ApiClientTest.kt
│   │   │   └── features/
│   │   │       └── session/
│   │   │           └── usecases/
│   │   │               └── SaveSessionUseCaseTest.kt
│   │   │
│   │   ├── androidMain/kotlin/chr/liverpool/superappcore/
│   │   │   └── core/
│   │   │       └── storage/
│   │   │           └── AndroidSecureStorage.kt  # actual class
│   │   │
│   │   ├── iosMain/kotlin/chr/liverpool/superappcore/
│   │   │   └── core/
│   │   │       └── storage/
│   │   │           └── IOSSecureStorage.kt      # actual class
│   │   │
│   │   └── jsMain/kotlin/chr/liverpool/superappcore/
│   │       └── core/
│   │           └── storage/
│   │               └── WebSecureStorage.kt      # actual class
│   │
│   ├── gradle/
│   │   ├── wrapper/
│   │   │   └── gradle-wrapper.properties
│   │   └── libs.versions.toml
│   │
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   ├── gradlew.bat
│   └── .gitignore
│
├── superapp-compose/                           # Proyecto 2: Android Compose (independiente)
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── kotlin/chr/liverpool/superapp/
│   │   │   │   ├── SuperAppApplication.kt
│   │   │   │   ├── MainActivity.kt
│   │   │   │   │
│   │   │   │   ├── flutter/
│   │   │   │   │   ├── FlutterEngineManager.kt
│   │   │   │   │   └── LoginFlutterActivity.kt
│   │   │   │   │
│   │   │   │   └── features/
│   │   │   │       ├── splash/
│   │   │   │       │   └── SplashScreen.kt
│   │   │   │       └── home/
│   │   │   │           ├── HomeScreen.kt
│   │   │   │           └── HomeViewModel.kt
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   └── build.gradle.kts
│   │
│   ├── gradle/
│   │   ├── wrapper/
│   │   │   └── gradle-wrapper.properties
│   │   └── libs.versions.toml
│   │
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradlew
│   ├── gradlew.bat
│   └── .gitignore
│
├── superapp-swiftui/                           # Proyecto 3: iOS SwiftUI (independiente)
│   ├── SuperApp.xcodeproj/
│   ├── SuperApp/
│   │   ├── App/
│   │   │   └── SuperAppApp.swift
│   │   ├── Features/
│   │   │   └── Home/
│   │   │       ├── HomeView.swift
│   │   │       └── HomeViewModel.swift
│   │   └── Frameworks/
│   │       └── SuperAppCore.xcframework        # Framework KMP
│   │
│   ├── Podfile (o Package.swift si usas SPM)
│   └── .gitignore
│
├── docs/
│   ├── ARCHITECTURE.md
│   ├── FLUTTER_INTEGRATION.md
│   ├── SETUP.md
│   └── KOIN_GUIDE.md
│
├── .gitignore                                  # Gitignore global del repo
├── PROJECT_PLAN.md                             # Este archivo
└── README.md
```

---

## 🚀 Fases de Implementación

### 📊 FASE 1: Proof of Concept (POC) - Integración Flutter 🎯

**Objetivo:** Demostrar que la integración Flutter + KMP funciona en **2-3 horas**

**Alcance mínimo:**
- SecureStorage básico (KMP)
- SaveSessionUseCase básico
- Home Android básico (Compose)
- Módulo Flutter Login integrado
- Method Channel funcionando
- Guardar JWT en SecureStorage

**Resultado esperado:** Login Flutter → Guardar token → Home nativo Android

---

#### Step 1.1: SecureStorage Básico (30 min) ⚡

**Objetivo:** Implementar SecureStorage mínimo funcional para guardar tokens

**Tareas:**
- [ ] Crear `superapp-core-kmp/src/commonMain/.../core/storage/SecureStorage.kt` (expect):
  ```kotlin
  expect class SecureStorage {
      suspend fun save(key: String, value: String)
      suspend fun get(key: String): String?
      suspend fun remove(key: String)
  }
  ```

- [ ] Crear `superapp-core-kmp/src/androidMain/.../core/storage/AndroidSecureStorage.kt` (actual):
  - [ ] Usar `EncryptedSharedPreferences`
  - [ ] Implementar métodos de la interface
  - [ ] Manejo básico de errores (try-catch)

- [ ] Crear `superapp-core-kmp/src/commonMain/.../core/utils/Constants.kt`:
  - [ ] Object con keys de storage:
    ```kotlin
    object StorageKeys {
        const val SESSION_JWT = "SESSION_JWT"
        const val SESSION_EMAIL = "SESSION_EMAIL"
        const val SESSION_PASSWORD = "SESSION_PASSWORD"  // temporal
    }
    ```

- [ ] Crear `superapp-core-kmp/src/commonMain/.../features/session/domain/usecases/SaveSessionUseCase.kt` (mínimo):
  - [ ] Recibe SecureStorage
  - [ ] Función `suspend operator fun invoke(jwt: String, email: String, password: String)`
  - [ ] Guarda en storage usando Constants

**Entregables:**
- SecureStorage funcionando en Android
- SaveSessionUseCase básico
- Constants con keys

**Criterios de Aceptación:**
- Código compila sin errores
- SecureStorage puede guardar/leer strings
- SaveSessionUseCase puede ser invocado

**Tiempo estimado:** 30 minutos

---

#### Step 1.2: Android App Básica + Flutter Setup (40 min) ⚡

**Objetivo:** App Android con Home básico y módulo Flutter agregado al proyecto

**Tareas:**

**A) App Android básica:**
- [ ] Crear proyecto en `superapp-compose/`
- [ ] Configurar `superapp-compose/settings.gradle.kts`:
  ```kotlin
  rootProject.name = "superapp-compose"
  
  pluginManagement {
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
      }
  }
  
  dependencyResolutionManagement {
      repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
      repositories {
          google()
          mavenCentral()
          mavenLocal()
      }
  }
  
  include(":app")
  
  // Composite build para consumir KMP local
  includeBuild("../superapp-core-kmp")
  ```

- [ ] Configurar `superapp-compose/app/build.gradle.kts`:
  - [ ] Agregar dependencia de `superapp-core-kmp`:
    ```kotlin
    dependencies {
        implementation("chr.liverpool:superapp-core-kmp:1.0.0")
        // UI
        implementation(libs.androidx.compose.ui)
        implementation(libs.androidx.compose.material3)
        implementation(libs.androidx.activity.compose)
    }
    ```
  - [ ] Configurar Compose

- [ ] Crear `SuperAppApplication.kt`:
  - [ ] Inicializar Koin (básico, solo proveer SecureStorage)

- [ ] Crear `MainActivity.kt`:
  - [ ] `setContent` con HomeScreen básico

- [ ] Crear `features/home/HomeScreen.kt`:
  - [ ] Composable simple con:
    - `Text("SuperApp - Home")`
    - `Button("Abrir Login Flutter")` → abre LoginFlutterActivity
    - `Text("JWT: ...")` que lee de storage (opcional para testing)

**B) Agregar módulo Flutter:**
- [ ] Copiar AAR del módulo Flutter al proyecto
- [ ] Agregar dependencia en `app/build.gradle.kts`
- [ ] Actualizar `AndroidManifest.xml` con permisos de Flutter

**Entregables:**
- App Android corre y muestra HomeScreen
- Módulo Flutter agregado al proyecto
- Botón para abrir Flutter (aún no hace nada)

**Criterios de Aceptación:**
- App Android inicia sin crashes
- HomeScreen se renderiza
- Gradle sync exitoso con Flutter module

**Tiempo estimado:** 40 minutos

---

#### Step 1.3: Method Channel + Integration End-to-End (50 min) ⚡

**Objetivo:** Conectar Flutter con KMP vía Method Channel y completar flujo

**Tareas:**

- [ ] Crear `superapp-compose/app/.../flutter/LoginFlutterActivity.kt`:
  - [ ] Extender `FlutterActivity`
  - [ ] Configurar `MethodChannel`:
    - Canal: `"com.superapp/login"`
    - Método: `"onLoginSuccess"`
    - Payload: `Map<String, Any>` con keys: `jwt`, `email`, `password`

  - [ ] En callback de `onLoginSuccess`:
    ```kotlin
    // Inyectar SaveSessionUseCase con Koin
    val saveSession: SaveSessionUseCase = get()
    
    // Guardar datos
    lifecycleScope.launch {
        saveSession(
            jwt = call.argument<String>("jwt") ?: "",
            email = call.argument<String>("email") ?: "",
            password = call.argument<String>("password") ?: ""
        )
        
        // Navegar a Home
        val intent = Intent(this@LoginFlutterActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
    ```

- [ ] Actualizar `HomeScreen.kt`:
  - [ ] Botón abre `LoginFlutterActivity`:
    ```kotlin
    Button(onClick = {
        val intent = Intent(context, LoginFlutterActivity::class.java)
        context.startActivity(intent)
    }) {
        Text("Abrir Login Flutter")
    }
    ```

  - [ ] Mostrar JWT guardado (para testing):
    ```kotlin
    val jwt by remember { 
        // Leer de storage vía ViewModel
    }.collectAsState()
    
    Text("JWT guardado: ${jwt?.take(20)}...")
    ```

- [ ] Actualizar `AndroidManifest.xml`:
  - [ ] Agregar `<activity android:name=".flutter.LoginFlutterActivity" />`

**Testing end-to-end:**
- [ ] Abrir app → HomeScreen
- [ ] Tocar botón → Abre Flutter Login
- [ ] Login exitoso en Flutter → Flutter llama Method Channel
- [ ] Nativo recibe datos → Guarda en SecureStorage
- [ ] Navega a Home → Muestra JWT guardado

**Entregables:**
- ✅ **DEMO FUNCIONANDO** 🎉
- LoginFlutterActivity con Method Channel configurado
- Flujo completo Login → Save → Home

**Criterios de Aceptación:**
- Login Flutter abre correctamente
- Method Channel recibe datos
- JWT se guarda en SecureStorage
- Home muestra JWT guardado
- Sin crashes en el flujo

**Tiempo estimado:** 50 minutos

---

### ✅ Checklist Fase 1 (POC)

- [ ] Step 1.1: SecureStorage básico
- [ ] Step 1.2: Android app + Flutter setup
- [ ] Step 1.3: Method Channel + Integration
- [ ] ✅ **DEMO funcionando** (Login Flutter → Guardar token → Home nativo)

**Total estimado:** 2 horas

---

### 📊 FASE 2: Arquitectura Completa (2-3 semanas)

**Objetivo:** Completar la arquitectura KMP con todos los componentes base, testing y iOS

---

#### Step 2.1: Core KMP Completo + Tests (1 semana)

**Objetivo:** Implementar todos los componentes base compartidos con tests

**Tareas:**

**A) Modelos y utilidades:**
- [ ] Crear `core/models/Result.kt`:
  - [ ] Sealed class: `Success`, `Error`, `Loading`
  - [ ] Extension functions: `map`, `getOrNull`, `onSuccess`, `onError`
  - [ ] KDoc completo

- [ ] Crear `core/models/AppError.kt`:
  - [ ] Sealed class: `Network`, `Auth`, `Validation`, `Storage`, `Unknown`
  - [ ] Función `Exception.toAppError()`
  - [ ] KDoc completo

- [ ] Mejorar `core/utils/Constants.kt`:
  - [ ] Agregar sección Network (base URLs, timeouts)
  - [ ] Agregar sección API (endpoints)
  - [ ] KDoc explicando secciones

- [ ] Crear `core/utils/Extensions.kt`:
  - [ ] String validations: `isValidEmail()`, `isValidPassword()`
  - [ ] Flow extensions: `asResult()`, `filterSuccess()`
  - [ ] Result extensions: `combineResults()`
  - [ ] KDoc completo

**B) Networking:**
- [ ] Crear `core/network/ApiClient.kt`:
  - [ ] Configurar `HttpClient` de Ktor
  - [ ] Instalar `ContentNegotiation` con JSON
  - [ ] Configurar timeouts y logging
  - [ ] Extension functions: `get<T>()`, `post<T>()`, `put<T>()`, `delete<T>()`
  - [ ] Retornar `Result<T>` automáticamente
  - [ ] Manejo de errores con `AppError`

- [ ] Crear `core/network/ApiConfig.kt`:
  - [ ] URLs base configurables
  - [ ] Timeouts configurables
  - [ ] Headers comunes

**C) Dependency Injection:**
- [ ] Mejorar `core/di/AppModule.kt`:
  - [ ] Proveer `SecureStorage` como singleton
  - [ ] Proveer `HttpClient` como singleton
  - [ ] Proveer `ApiClient` como singleton
  - [ ] Proveer `SessionRepository` como singleton
  - [ ] Proveer todos los UseCases como factory
  - [ ] Comentarios explicativos

**D) Testing:**
- [ ] `commonTest/core/models/ResultTest.kt`:
  - [ ] Test creación de `Success`, `Error`, `Loading`
  - [ ] Test `map()` transforma correctamente
  - [ ] Test `getOrNull()` retorna valor o null
  - [ ] Test `onSuccess()` y `onError()` callbacks

- [ ] `commonTest/core/models/AppErrorTest.kt`:
  - [ ] Test mapeo de excepciones a errores
  - [ ] Test creación de cada tipo de error

- [ ] `commonTest/core/network/ApiClientTest.kt`:
  - [ ] Mock de respuestas HTTP exitosas
  - [ ] Mock de respuestas HTTP con error
  - [ ] Test que retorna `Result.Success`
  - [ ] Test que retorna `Result.Error`
  - [ ] Test timeouts

**Entregables:**
- Core KMP completo con:
  - Result, AppError, Constants, Extensions
  - ApiClient funcional con Ktor
  - AppModule completo
- Tests con 80%+ cobertura en core

**Criterios de Aceptación:**
- `./gradlew :superapp-core-kmp:testDebugUnitTest` pasa
- Cobertura > 80% en core
- KDoc completo sin warnings

**Tiempo estimado:** 1 semana

---

#### Step 2.2: Session Feature Completa + Tests (3-4 días)

**Objetivo:** Implementar gestión completa de sesión con persistencia y validación

**Tareas en `commonMain/`:**

- [ ] Mejorar `features/session/domain/models/Session.kt`:
  - [ ] Data class con: `jwt`, `userId`, `email`
  - [ ] Función `isValid(): Boolean` (validar si jwt no expiró)
  - [ ] Serializable con Kotlinx Serialization
  - [ ] KDoc

- [ ] Crear `features/session/domain/models/User.kt`:
  - [ ] Data class: `id`, `email`, `name`
  - [ ] Serializable
  - [ ] KDoc

- [ ] Crear `features/session/domain/repository/SessionRepository.kt`:
  - [ ] Interface con:
    ```kotlin
    suspend fun saveSession(session: Session): Result<Unit>
    suspend fun getSession(): Result<Session?>
    suspend fun clearSession(): Result<Unit>
    fun isSessionActive(): Flow<Boolean>
    ```
  - [ ] KDoc explicando cada método

- [ ] Crear `features/session/data/SessionRepositoryImpl.kt`:
  - [ ] Implementar interface
  - [ ] Usar `SecureStorage` para persistir
  - [ ] Serializar `Session` a JSON
  - [ ] Implementar `isSessionActive` con `Flow`
  - [ ] Manejo de errores con `Result`

- [ ] Mejorar UseCases existentes:
  - [ ] `SaveSessionUseCase.kt`:
    - [ ] Validar datos antes de guardar
    - [ ] Retornar `Result<Unit>`

  - [ ] `GetSessionUseCase.kt` (nuevo):
    - [ ] Obtener sesión de storage
    - [ ] Retornar `Result<Session?>`

  - [ ] `CheckSessionUseCase.kt` (nuevo):
    - [ ] Retornar `Flow<Boolean>`
    - [ ] Validar que sesión existe y es válida

  - [ ] `ClearSessionUseCase.kt` (nuevo):
    - [ ] Limpiar sesión de storage
    - [ ] Retornar `Result<Unit>`

**Testing:**
- [ ] `commonTest/features/session/`:
  - [ ] `SaveSessionUseCaseTest.kt`
  - [ ] `GetSessionUseCaseTest.kt`
  - [ ] `CheckSessionUseCaseTest.kt`
  - [ ] `ClearSessionUseCaseTest.kt`
  - [ ] `SessionRepositoryImplTest.kt` (con mock de SecureStorage)
  - [ ] Usar Turbine para `Flow` testing
  - [ ] Estructura Given-When-Then

**Entregables:**
- Session feature completa
- Repository + UseCases
- Tests con 90%+ cobertura

**Criterios de Aceptación:**
- Todos los tests pasan
- Cobertura > 90% en session feature
- Session se persiste correctamente
- Flow de validación funciona

**Tiempo estimado:** 3-4 días

---

#### Step 2.3: Android App Completa (3-4 días)

**Objetivo:** App Android completa con navegación, splash, home mejorado

**Tareas en `superapp-compose/`:**

**A) Splash Screen:**
- [ ] Crear `features/splash/SplashScreen.kt`:
  - [ ] Composable con logo/branding
  - [ ] LaunchedEffect que:
    - Espera 1 segundo
    - Verifica sesión activa (via ViewModel)
    - Navega a Home o Login según resultado

- [ ] Crear `features/splash/SplashViewModel.kt`:
  - [ ] Inyectar `CheckSessionUseCase`
  - [ ] `StateFlow<Boolean>` con `isSessionActive`
  - [ ] Función `checkSession()`

**B) Home Screen mejorado:**
- [ ] Mejorar `features/home/HomeScreen.kt`:
  - [ ] Scaffold con TopAppBar
  - [ ] Grid de módulos (hardcoded por ahora):
    ```kotlin
    LazyVerticalGrid(columns = GridCells.Fixed(2)) {
        items(modules) { module ->
            ModuleCard(
                name = module.name,
                icon = module.icon,
                onClick = { viewModel.onModuleClick(module.id) }
            )
        }
    }
    ```
  - [ ] BottomNavigationBar con:
    - Home (icon: Home)
    - Perfil (icon: Person) - placeholder
    - Salir (icon: Logout) → `viewModel.onLogoutClick()`

- [ ] Crear `features/home/HomeViewModel.kt`:
  - [ ] Inyectar `GetSessionUseCase`, `ClearSessionUseCase`
  - [ ] `StateFlow<List<Module>>` con módulos hardcoded
  - [ ] `StateFlow<Session?>` con sesión actual
  - [ ] `onModuleClick(moduleId)` → navegar a módulo Flutter
  - [ ] `onLogoutClick()` → limpiar sesión → navegar a Login

- [ ] Crear `features/home/components/ModuleCard.kt`:
  - [ ] Card de Material3
  - [ ] Icon + Text
  - [ ] Ripple effect al hacer click

**C) Navegación completa:**
- [ ] Actualizar `MainActivity.kt`:
  - [ ] Leer intent extras para determinar destino inicial
  - [ ] Si viene de Login exitoso → mostrar Home
  - [ ] Si es inicio normal → mostrar Splash

- [ ] Mejorar `LoginFlutterActivity.kt`:
  - [ ] Al recibir login exitoso:
    - Guardar sesión via `SaveSessionUseCase`
    - Navegar a `MainActivity` con flag `DESTINATION=HOME`
    - Usar intent flags correctos: `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`

**Entregables:**
- SplashScreen con lógica de sesión
- HomeScreen mejorado con grid de módulos
- Navegación completa funcionando
- Logout funcional

**Criterios de Aceptación:**
- Splash verifica sesión correctamente
- Home muestra grid de módulos
- Login guarda sesión y navega a Home
- Logout limpia sesión y vuelve a Login
- Navegación sin loops ni crashes

**Tiempo estimado:** 3-4 días

---

#### Step 2.4: iOS Setup Básico (2-3 días)

**Objetivo:** Configurar proyecto iOS y demostrar que consume el framework KMP

**Tareas:**

**A) Export KMP para iOS:**
- [ ] Configurar `superapp-core-kmp/build.gradle.kts`:
  - [ ] Targets iOS: `iosX64`, `iosArm64`, `iosSimulatorArm64`
  - [ ] Configurar binaries framework:
    ```kotlin
    binaries.framework {
        baseName = "SuperAppCore"
        isStatic = true
    }
    ```

- [ ] Crear `iosMain/core/storage/IOSSecureStorage.kt`:
  - [ ] Implementar `actual class IOSSecureStorage`
  - [ ] Usar Keychain (wrapper básico)
  - [ ] Implementar métodos de la interface

- [ ] Generar framework:
  ```bash
  cd superapp-core-kmp/
  ./gradlew assembleXCFramework
  ```

**B) Proyecto iOS en `superapp-swiftui/`:**
- [ ] Crear proyecto iOS en Xcode
- [ ] Configurar SPM para importar framework KMP:
  ```swift
  // Package.swift
  let package = Package(
      name: "SuperApp",
      platforms: [.iOS(.v14)],
      targets: [
          .executableTarget(
              name: "SuperApp",
              dependencies: ["SuperAppCore"]
          ),
          .binaryTarget(
              name: "SuperAppCore",
              path: "../superapp-core-kmp/build/XCFrameworks/release/SuperAppCore.xcframework"
          )
      ]
  )
  ```

- [ ] Crear `Features/Home/HomeView.swift`:
  - [ ] SwiftUI view básico
  - [ ] Importar `SuperAppCore`
  - [ ] Llamar a un UseCase de KMP (ej: `CheckSessionUseCase`)
  - [ ] Mostrar resultado en UI

**C) Demo iOS:**
- [ ] App iOS inicia
- [ ] HomeView se renderiza
- [ ] Llama a lógica KMP
- [ ] Muestra resultado en pantalla

**Entregables:**
- XCFramework generado correctamente
- Proyecto iOS funcional en `superapp-swiftui/`
- HomeView consume lógica KMP

**Criterios de Aceptación:**
- `./gradlew :superapp-core-kmp:assembleXCFramework` exitoso
- App iOS compila sin errores
- Lógica KMP es accesible desde Swift
- No crashes al ejecutar en simulador

**Tiempo estimado:** 2-3 días

---

### ✅ Checklist Fase 2 (Arquitectura Completa)

- [ ] Step 2.1: Core KMP completo + Tests
- [ ] Step 2.2: Session feature completa + Tests
- [ ] Step 2.3: Android app completa
- [ ] Step 2.4: iOS setup básico
- [ ] ✅ **Arquitectura KMP sólida y funcional**

**Total estimado:** 2-3 semanas

---

### 📊 FASE 3: Migración Login a Nativo (3-4 semanas)

**Objetivo:** Migrar el módulo de Login de Flutter a KMP + UIs nativas

**Nota:** Esta fase se ejecutará **DESPUÉS** de completar Fase 2

---

#### Step 3.1: Login Module Core (KMP) - 1-2 semanas

**Objetivo:** Crear `login-module-kmp` en repo separado con lógica completa

**Tareas:**

**A) Setup del repositorio:**
- [ ] Crear repo `login-module-kmp`
- [ ] Configurar proyecto KMP (library, no application)
- [ ] Configurar exports: AAR (Android), XCFramework (iOS), JS (Web)
- [ ] Agregar dependencias: Koin, Ktor, Kotlinx Serialization

**B) Domain Layer:**
- [ ] Crear `domain/models/LoginRequest.kt`
- [ ] Crear `domain/models/LoginResponse.kt`
- [ ] Crear `domain/repository/LoginRepository.kt` (interface)
- [ ] Crear UseCases:
  - [ ] `LoginWithCredentialsUseCase.kt`
  - [ ] `ValidateEmailUseCase.kt`
  - [ ] `ValidatePasswordUseCase.kt`

**C) Data Layer:**
- [ ] Crear `data/api/LoginApi.kt` (Ktor client)
- [ ] Crear `data/LoginRepositoryImpl.kt`
- [ ] Implementar llamadas HTTP al backend
- [ ] Manejo de errores con `Result<T>` y `AppError`

**D) DI:**
- [ ] Crear `di/LoginModule.kt` (Koin)
- [ ] Proveer repository y usecases

**E) Testing:**
- [ ] Tests unitarios de UseCases
- [ ] Tests de Repository (con mocks)
- [ ] Cobertura > 90%

**Entregables:**
- `login-module-kmp` con lógica completa
- Exports funcionando (AAR, XCFramework, JS)
- Tests pasando

**Criterios de Aceptación:**
- Repo separado funcionando
- Lógica de login completa
- Tests > 90% cobertura
- Exports exitosos

**Tiempo estimado:** 1-2 semanas

---

#### Step 3.2: Login UI Android (Compose) - 3-5 días

**Objetivo:** UI nativa Android para login usando la lógica KMP

**Tareas en `superapp-compose/`:**

- [ ] Agregar dependencia de `login-module-kmp` (AAR)
- [ ] Crear `features/login/LoginScreen.kt`:
  - [ ] Composable con campos: email, password
  - [ ] Botones: "Login", "¿Olvidaste contraseña?"
  - [ ] Validación en tiempo real (via UseCases KMP)
  - [ ] Mostrar errores por campo
  - [ ] Loading state durante login

- [ ] Crear `features/login/LoginViewModel.kt`:
  - [ ] Inyectar `LoginWithCredentialsUseCase` (de KMP)
  - [ ] Inyectar `SaveSessionUseCase` (de SuperAppCore)
  - [ ] StateFlow con UI state
  - [ ] Función `onLoginClick()`
  - [ ] Manejo de errores con `AppError`

- [ ] Actualizar navegación:
  - [ ] Splash navega a LoginScreen si no hay sesión
  - [ ] Login exitoso navega a Home

**Entregables:**
- LoginScreen nativo en Compose
- LoginViewModel conectado a lógica KMP
- Flujo completo funcionando

**Criterios de Aceptación:**
- UI se renderiza correctamente
- Validaciones funcionan
- Login exitoso guarda sesión
- Navegación correcta
- Sin crashes

**Tiempo estimado:** 3-5 días

---

#### Step 3.3: Login UI iOS (SwiftUI) - 3-5 días

**Objetivo:** UI nativa iOS para login usando la misma lógica KMP

**Tareas en `superapp-swiftui/`:**

- [ ] Importar `LoginModule.xcframework`
- [ ] Crear `Features/Login/LoginView.swift`:
  - [ ] SwiftUI view con campos: email, password
  - [ ] Botones: "Login", "¿Olvidaste contraseña?"
  - [ ] Validación en tiempo real
  - [ ] Loading state

- [ ] Crear `Features/Login/LoginViewModel.swift`:
  - [ ] ObservableObject
  - [ ] Usar `LoginWithCredentialsUseCase` (de KMP)
  - [ ] Usar `SaveSessionUseCase` (de SuperAppCore KMP)
  - [ ] @Published properties para UI state
  - [ ] Función `onLoginClick()`

- [ ] Actualizar navegación iOS:
  - [ ] NavigationStack con rutas
  - [ ] Splash verifica sesión
  - [ ] Si no hay sesión → LoginView
  - [ ] Login exitoso → HomeView

**Entregables:**
- LoginView nativo en SwiftUI
- LoginViewModel conectado a lógica KMP
- Flujo completo iOS funcionando

**Criterios de Aceptación:**
- UI se renderiza en iOS
- Lógica KMP funciona desde Swift
- Login guarda sesión
- Navegación correcta
- Sin crashes

**Tiempo estimado:** 3-5 días

---

#### Step 3.4: Remover Flutter Login (1 día)

**Objetivo:** Eliminar dependencia del módulo Flutter de Login

**Tareas:**
- [ ] Remover `LoginFlutterActivity.kt` de `superapp-compose/`
- [ ] Remover dependencia AAR de Flutter Login
- [ ] Limpiar AndroidManifest
- [ ] Actualizar navegación para usar LoginScreen nativo
- [ ] Testing de regresión

**Entregables:**
- Flutter Login completamente removido
- Solo login nativo funciona

**Criterios de Aceptación:**
- App funciona sin Flutter Login
- Flujo completo nativo Android + iOS
- Sin dependencias de Flutter para login

**Tiempo estimado:** 1 día

---

### ✅ Checklist Fase 3 (Migración Login)

- [ ] Step 3.1: Login module core (KMP)
- [ ] Step 3.2: Login UI Android (Compose)
- [ ] Step 3.3: Login UI iOS (SwiftUI)
- [ ] Step 3.4: Remover Flutter Login
- [ ] ✅ **Login 100% nativo en Android + iOS**

**Total estimado:** 3-4 semanas

---

## 📊 Flujo de Navegación Completo (Post-Migración)

```
┌─────────────┐
│   Splash    │ (Nativo - Compose/SwiftUI)
│  Screen     │
└──────┬──────┘
       │
       ├─(No hay sesión)────────────────┐
       │                                 │
       ├─(Hay sesión válida)─────┐      │
       │                          │      │
       ▼                          ▼      ▼
┌─────────────┐           ┌─────────────┐
│    Home     │◄──────────│   Login     │ (Nativo - Compose/SwiftUI)
│   Screen    │  Success  │   Screen    │ (lógica en login-module-kmp)
│  (Nativo)   │           │   (Nativo)  │
└──────┬──────┘           └─────────��───┘
       │
       ├─(Toca módulo)────────────┐
       │                           │
       ├─(Logout)─────────────────┼────────┐
       │                           │        │
       ▼                           ▼        │
┌─────────────┐           ┌─────────────┐  │
│   Módulo X  │           │    Lógica   │  │
│  (Nativo o  │           │   Compartida│  │
│   Flutter)  │◄──────────│     KMP     │  │
└─────────────┘           └─────────────┘  │
                                  │
                                  ▼(Volver a Login)
```

---

## 🎓 Acuerdos y Consideraciones Técnicas

### Integración Flutter (Temporal - Fase 1 y 2)
1. **AAR ya generado**: Usuario tiene AAR del Flutter module
2. **Entry points**: Módulos identificados por entry points
3. **Method Channel del Login**:
  - Nombre: `com.superapp/login`
  - Método success: `onLoginSuccess`
  - Payload: `{ jwt: String, email: String, password: String }`
  - Flutter maneja sus propios errores de UI

4. **Importante:** Esta integración es **temporal** y se remueve en Fase 3

### Secure Storage (Crítico)
1. **Compartido entre KMP y Flutter:**
  - Android: `EncryptedSharedPreferences` con **mismo alias**
  - iOS: Keychain con **mismo access group**
  - Keys deben ser idénticas en Flutter y KMP

2. **Keys estandarizadas** (definidas en `Constants.kt`):
   ```kotlin
   SESSION_JWT = "SESSION_JWT"
   SESSION_EMAIL = "SESSION_EMAIL"
   SESSION_USER_ID = "SESSION_USER_ID"
   MODULE_TOKEN_{moduleId} = "MODULE_TOKEN_{moduleId}"
   ```

3. **Configuración Android:**
   ```kotlin
   // Mismo alias que usa flutter_secure_storage
   val masterKey = MasterKey.Builder(context)
       .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
       .build()
   
   val prefs = EncryptedSharedPreferences.create(
       context,
       "FlutterSecureStorage",  // ← Mismo nombre
       masterKey,
       // ...
   )
   ```

4. **Configuración iOS:**
   ```swift
   // Mismo keychain access group
   let query: [String: Any] = [
       kSecAttrAccessGroup as String: "com.superapp.shared"
   ]
   ```

### Koin - Inyección de Dependencias
1. **Inicialización:**
  - Android: `Application.onCreate()` en `superapp-compose/`
  - iOS: Función `initKoin()` llamada desde `@main` en `superapp-swiftui/`

2. **Módulos:**
  - `AppModule` (común en KMP): Dependencias compartidas
  - `AndroidModule` (en superapp-compose): Context, implementaciones Android
  - `IOSModule` (en superapp-swiftui): Implementaciones iOS

3. **Scopes:**
  - `single { }`: Singletons (Repository, ApiClient, SecureStorage)
  - `factory { }`: Nuevas instancias (UseCases, ViewModels)

### Testing
1. **Cobertura objetivo:**
  - Core: > 80%
  - UseCases: > 90%
  - Repository: > 80%

2. **Estructura de tests:**
   ```kotlin
   @Test
   fun `descripcion del caso de prueba`() {
       // Given (Arrange)
       val expected = ...
       
       // When (Act)
       val result = useCase.invoke()
       
       // Then (Assert)
       assertEquals(expected, result)
   }
   ```

3. **Herramientas:**
  - Mockk para mocks
  - Turbine para Flow testing
  - Coroutines Test para suspend functions

### Navegación
1. **Android (en superapp-compose/):**
  - Compose Navigation (dentro de screens nativas)
  - Intents para abrir módulos Flutter (temporal)
  - Intent flags importantes:
    - Login → Home: `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`
    - Logout: `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`

2. **iOS (en superapp-swiftui/):**
  - SwiftUI NavigationStack
  - Rutas definidas en enum
  - Deep linking preparado

### Documentación
1. **KDoc obligatorio** en:
  - Todas las clases públicas
  - Funciones públicas
  - Propiedades públicas no obvias

2. **Comentarios inline** para:
  - Lógica compleja
  - Decisiones de diseño no obvias
  - TODOs temporales

3. **README por feature** explicando propósito

### Dependencias entre Proyectos
1. **superapp-compose depende de superapp-core-kmp:**
   ```kotlin
   // superapp-compose/settings.gradle.kts
   includeBuild("../superapp-core-kmp")
   ```

2. **superapp-swiftui depende de superapp-core-kmp:**
   ```bash
   # Generar framework
   cd superapp-core-kmp/
   ./gradlew assembleXCFramework
   
   # Importar en Xcode vía SPM o manual
   ```

---

## ❓ Preguntas Pendientes para Definir

### Flutter Module (Fase 1)
- [x] Nombre del MethodChannel: `com.superapp/login`
- [x] Datos enviados: `{ jwt, email, password }`
- [ ] ¿Entry point exacto del módulo Flutter?
- [ ] ¿Otros métodos del MethodChannel además de `onLoginSuccess`?

### Backend/API (Fase 2)
- [ ] Base URL del backend (para `ApiConfig.kt`)
- [ ] Endpoints específicos:
  - Login: `POST /auth/login`?
  - Refresh token: `POST /auth/refresh`?
  - Logout: `POST /auth/logout`?
- [ ] Headers comunes requeridos
- [ ] Formato de respuesta del backend

### Diseño UI (Fase 2-3)
- [ ] Diseño visual del Home (grid de módulos)
- [ ] ¿Módulos tendrán íconos? ¿De dónde vienen?
- [ ] ¿Cuántos módulos aproximadamente en el grid?
- [ ] ¿Colores/tema de la app?

### iOS (Fase 2-3)
- [ ] Nombre del proyecto iOS
- [ ] Versión mínima de iOS (14.0+?)
- [ ] ¿Bundle ID?
- [ ] ¿Configuración de firma?

---

## 📈 Checklist de Progreso General

### ✅ Pre-Fase: Fundación
- [x] Step 1: Estructura de carpetas + Docs
- [x] Step 2: Dependencias configuradas

### 🎯 FASE 1: POC (2-3 horas)
- [ ] Step 1.1: SecureStorage básico
- [ ] Step 1.2: Android app + Flutter setup
- [ ] Step 1.3: Method Channel + Integration
- [ ] ✅ **DEMO funcionando**

### 🏗️ FASE 2: Arquitectura Completa (2-3 semanas)
- [ ] Step 2.1: Core KMP completo + Tests
- [ ] Step 2.2: Session feature completa
- [ ] Step 2.3: Android app completa
- [ ] Step 2.4: iOS setup básico
- [ ] ✅ **Arquitectura sólida**

### 🚀 FASE 3: Migración Login (3-4 semanas)
- [ ] Step 3.1: Login module core (KMP)
- [ ] Step 3.2: Login UI Android
- [ ] Step 3.3: Login UI iOS
- [ ] Step 3.4: Remover Flutter Login
- [ ] ✅ **Login 100% nativo**

### 🔮 Post-Plan (Futuro)
- [ ] Migrar otros módulos (pagos, transferencias, etc.)
- [ ] Grid dinámico de módulos
- [ ] Tests de integración
- [ ] CI/CD completo
- [ ] Implementación Web completa

---

## 📝 Notas Importantes

### Para el Desarrollador
- Este plan es **iterativo** y se ajusta según aprendizajes
- **Prioridad 1:** Demostrar el concepto (Fase 1)
- **Prioridad 2:** Arquitectura sólida (Fase 2)
- **Prioridad 3:** Migración progresiva (Fase 3)
- Cada fase se debe completar antes de avanzar a la siguiente
- Los tests son **obligatorios**, no opcionales

### Para el Instructor (GitHub Copilot)
- Explicar conceptos de KMP cuando se implementen
- Justificar decisiones arquitectónicas
- Mostrar mejores prácticas de Kotlin/KMP
- Comparar con Swift/Dart cuando sea útil
- Revisar tests y sugerir casos adicionales
- Enfocarse en enseñanza, no solo en código

### Convenciones de Código
- **Nombres:** Inglés (código), Español (documentación/comentarios)
- **KDoc:** En español para claridad
- **Async:** Usar `suspend` para operaciones async
- **State:** Preferir `Flow` sobre `LiveData`
- **Estados/Resultados:** Usar sealed classes
- **Nullability:** Aprovechar null safety de Kotlin
- **Immutability:** Usar `val` por defecto, `var` solo cuando necesario

---

## 🔄 Historial de Cambios

| Fecha | Versión | Cambios |
|-------|---------|---------|
| 2025-03-11 | 1.0 | Plan inicial creado |
| 2025-03-14 | 1.1 | Actualizado progreso: Steps 1-2 completados |
| 2026-03-16 | 2.0 | **Restructuración completa:** Arquitectura de monorepo con 3 proyectos independientes (superapp-core-kmp, superapp-compose, superapp-swiftui), 3 fases definidas (POC → Arquitectura → Migración), módulos en repos separados, priorización de demo rápida |

---

**Estado Actual:** 🟢 En Desarrollo Activo - Listo para Fase 1 (POC)

**Próximo Paso:** Ejecutar Step 1.1 - Crear SecureStorage básico (30 min)

**Última Actualización:** 16-marzo-2026

---

## 🎯 Meta Inmediata (próximas 3 horas)

**Objetivo:** ✅ **DEMO FUNCIONANDO** - Login Flutter → Guardar token → Home nativo

**Flujo esperado:**
1. Abrir app Android → HomeScreen básico
2. Tocar botón "Abrir Login Flutter"
3. Login Flutter abre y usuario ingresa credenciales
4. Login exitoso → Flutter envía `{ jwt, email, password }` vía Method Channel
5. Android recibe datos → Guarda en SecureStorage (KMP)
6. Navega a HomeScreen → Muestra JWT guardado

**Tiempo:** 2-3 horas

**¿Listo para empezar?** 🚀