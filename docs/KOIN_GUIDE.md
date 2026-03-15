# 💉 Guía de Koin - Inyección de Dependencias

> **Última actualización:** 12-marzo-2026  
> **Estado:** 📝 Documento base - Se completará en Step 4

---

## 📌 Índice

- [¿Qué es Inyección de Dependencias?](#qué-es-inyección-de-dependencias)
- [¿Por qué Koin?](#por-qué-koin)
- [Conceptos Básicos](#conceptos-básicos)
- [Definir Módulos](#definir-módulos)
- [Inicializar Koin](#inicializar-koin)
- [Inyectar Dependencias](#inyectar-dependencias)
- [Ejemplos Prácticos](#ejemplos-prácticos)
- [Testing con Koin](#testing-con-koin)

---

## 🤔 ¿Qué es Inyección de Dependencias?

### El Problema sin DI

Imagina que tienes un `HomeViewModel` que necesita un `SessionRepository`:

```kotlin
// ❌ SIN Inyección de Dependencias
class HomeViewModel {
    // ViewModel crea sus propias dependencias
    private val storage = AndroidSecureStorage(context)
    private val repository = SessionRepositoryImpl(storage)
    
    fun loadSession() {
        val session = repository.getSession()
        // ...
    }
}
```

**Problemas:**
- ❌ **Acoplamiento fuerte** - HomeViewModel depende de implementaciones concretas
- ❌ **Difícil de testear** - No puedes usar un repository fake en tests
- ❌ **Código duplicado** - Cada clase crea sus propias dependencias
- ❌ **Difícil de cambiar** - Si cambias `SessionRepositoryImpl`, debes modificar todas las clases que lo usan

---

### La Solución con DI

```kotlin
// ✅ CON Inyección de Dependencias
class HomeViewModel(
    private val repository: SessionRepository // ✅ Recibe la dependencia
) {
    fun loadSession() {
        val session = repository.getSession()
        // ...
    }
}
```

**Ventajas:**
- ✅ **Bajo acoplamiento** - Depende de la interface, no de la implementación
- ✅ **Testeable** - Puedes inyectar un mock en tests
- ✅ **Reutilizable** - La instancia de repository se comparte
- ✅ **Fácil de cambiar** - Cambias la implementación en un solo lugar

---

## 💡 ¿Por qué Koin?

### Koin vs Dagger/Hilt

| Característica | Koin | Dagger/Hilt |
|----------------|------|-------------|
| **Curva de aprendizaje** | ✅ Fácil | ❌ Difícil |
| **Configuración** | ✅ DSL simple | ❌ Anotaciones complejas |
| **KMP Support** | ✅ Nativo | ❌ Solo Android |
| **Generación de código** | ✅ No requiere | ❌ Sí requiere |
| **Performance** | ⚠️ Runtime resolution | ✅ Compile-time |
| **Debugging** | ✅ Fácil (errores claros) | ❌ Difícil |

**Para este proyecto elegimos Koin porque:**
1. ✅ Funciona nativamente en KMP
2. ✅ DSL más simple para aprender Kotlin
3. ✅ Documentación clara
4. ✅ Suficientemente rápido para apps medianas

---

## 🧱 Conceptos Básicos

### 1. **Module** (Módulo)

Un módulo es un **contenedor** de dependencias:

```kotlin
val appModule = module {
    // Aquí defines qué proveer y cómo
}
```

### 2. **single** (Singleton)

Crea **UNA sola instancia** que se reutiliza siempre:

```kotlin
module {
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    //      ▲                         ▲               ▲
    //      |                         |               └── Obtiene dependencias
    //      |                         └── Implementación concreta
    //      └── Tipo de la interface
}

// Cada vez que pidas SessionRepository, obtienes la MISMA instancia
```

**Cuándo usar:**
- ✅ Repositorios
- ✅ ApiClient
- ✅ Database
- ✅ Storage
- ❌ ViewModels (usa `viewModel`)

---

### 3. **factory** (Fábrica)

Crea una **nueva instancia** cada vez:

```kotlin
module {
    factory { SaveSessionUseCase(get()) }
}

// Cada vez que pidas SaveSessionUseCase, obtienes una instancia NUEVA
```

**Cuándo usar:**
- ✅ UseCases (suelen ser stateless)
- ✅ Objetos ligeros
- ❌ ViewModels (usa `viewModel`)
- ❌ Repositories (usa `single`)

---

### 4. **viewModel** (ViewModel)

Específico para Android ViewModels:

```kotlin
module {
    viewModel { HomeViewModel(get(), get()) }
}

// Se integra con el ciclo de vida de Android
```

**Cuándo usar:**
- ✅ Siempre para ViewModels de Android
- ✅ Se destruye automáticamente cuando el Fragment/Activity se destruye

---

### 5. **get()** (Obtener dependencia)

Dentro de un módulo, `get()` obtiene otra dependencia:

```kotlin
module {
    single<SecureStorage> { AndroidSecureStorage(get()) }
    //                                             ▲
    //                                             └── Obtiene Context automáticamente
    
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    //                                                 ▲
    //                                                 └── Obtiene SecureStorage
}
```

---

## 📦 Definir Módulos

### Ejemplo Completo del Proyecto

```kotlin
// commonMain/core/di/AppModule.kt

val appModule = module {
    
    // ═══════════════════════════════════════
    // CORE - Componentes base compartidos
    // ═══════════════════════════════════════
    
    // ApiClient - Singleton (una sola instancia de HTTP client)
    single<ApiClient> {
        ApiClient(
            baseUrl = ApiConfig.BASE_URL,
            timeout = ApiConfig.TIMEOUT
        )
    }
    
    // SecureStorage - Expect/Actual (implementación específica por plataforma)
    single<SecureStorage> {
        // Android proveerá AndroidSecureStorage
        // iOS proveerá IOSSecureStorage
        get() // Koin resolverá la implementación actual
    }
    
    // ═══════════════════════════════════════
    // FEATURE: Session
    // ═══════════════════════════════════════
    
    // Repository - Singleton (cachea datos)
    single<SessionRepository> {
        SessionRepositoryImpl(
            secureStorage = get()
        )
    }
    
    // UseCases - Factory (stateless, no necesitan ser singleton)
    factory {
        SaveSessionUseCase(
            repository = get()
        )
    }
    
    factory {
        CheckSessionUseCase(
            repository = get()
        )
    }
    
    factory {
        GetModuleTokenUseCase(
            apiClient = get(),
            repository = get()
        )
    }
    
    factory {
        ClearSessionUseCase(
            repository = get()
        )
    }
}
```

```kotlin
// androidMain/core/di/AndroidModule.kt

val androidModule = module {
    
    // Context de la aplicación
    single<Context> {
        androidContext() // Función especial de Koin Android
    }
    
    // Implementación actual de SecureStorage para Android
    single<SecureStorage> {
        AndroidSecureStorage(
            context = get()
        )
    }
    
    // ViewModels específicos de Android
    viewModel {
        HomeViewModel(
            getModuleTokenUseCase = get(),
            clearSessionUseCase = get()
        )
    }
    
    viewModel {
        SplashViewModel(
            checkSessionUseCase = get()
        )
    }
}
```

---

## 🚀 Inicializar Koin

### Android

```kotlin
// androidMain/SuperAppCoreApplication.kt

class SuperAppCoreApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Inicializar Koin
        startKoin {
            // Habilitar logs solo en debug
            if (BuildConfig.DEBUG) {
                logger(AndroidLogger())
            }
            
            // Proveer context de Android
            androidContext(this@SuperAppCoreApplication)
            
            // Cargar módulos
            modules(
                appModule,      // Módulo compartido (common)
                androidModule   // Módulo específico Android
            )
        }
    }
}
```

**No olvides registrar en `AndroidManifest.xml`:**
```xml
<application
    android:name=".SuperAppCoreApplication"
    ... >
</application>
```

---

### iOS (Futuro)

```kotlin
// iosMain/core/di/IOSKoinHelper.kt

object IOSKoinHelper {
    
    fun initKoin() {
        startKoin {
            modules(
                appModule,  // Módulo compartido
                iosModule   // Módulo específico iOS
            )
        }
    }
}
```

**Llamar desde Swift:**
```swift
// AppDelegate.swift
import ComposeApp

@main
class AppDelegate: UIResponder, UIApplicationDelegate {
    
    func application(_ application: UIApplication, ...) -> Bool {
        IOSKoinHelperKt.initKoin() // Inicializar Koin
        return true
    }
}
```

---

## 💉 Inyectar Dependencias

### En ViewModels (Compose)

```kotlin
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel() // ✅ Inyección automática
) {
    val state by viewModel.state.collectAsState()
    // ...
}
```

### En Clases Regulares

```kotlin
class SaveSessionUseCase(
    private val repository: SessionRepository
) {
    // Koin inyecta automáticamente cuando creas la instancia:
    // val useCase: SaveSessionUseCase by inject()
}
```

### En Activities

```kotlin
class MainActivity : ComponentActivity() {
    
    // Opción 1: Lazy injection
    private val sessionRepository: SessionRepository by inject()
    
    // Opción 2: Direct get
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = get<SessionRepository>()
    }
}
```

---

## 📝 Ejemplos Prácticos

### Ejemplo 1: Crear y Usar un UseCase

**1. Definir el UseCase:**
```kotlin
// commonMain/features/session/domain/usecases/SaveSessionUseCase.kt

class SaveSessionUseCase(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(session: Session): Result<Unit> {
        // Validación de negocio
        if (session.jwt.isBlank()) {
            return Result.Error(ValidationError("JWT vacío"))
        }
        
        // Delegar a repository
        return repository.saveSession(session)
    }
}
```

**2. Registrar en Koin:**
```kotlin
// commonMain/core/di/AppModule.kt

val appModule = module {
    factory { SaveSessionUseCase(get()) }
}
```

**3. Usar en ViewModel:**
```kotlin
// androidMain/features/home/HomeViewModel.kt

class HomeViewModel(
    private val saveSessionUseCase: SaveSessionUseCase // ✅ Inyectado por Koin
) : ViewModel() {
    
    fun saveSession(session: Session) {
        viewModelScope.launch {
            when (val result = saveSessionUseCase(session)) {
                is Result.Success -> { /* ... */ }
                is Result.Error -> { /* ... */ }
            }
        }
    }
}
```

**4. Registrar ViewModel:**
```kotlin
// androidMain/core/di/AndroidModule.kt

val androidModule = module {
    viewModel { HomeViewModel(get()) }
    //                        ▲
    //                        └── Koin inyecta SaveSessionUseCase automáticamente
}
```

---

### Ejemplo 2: Dependencias Múltiples

```kotlin
class GetModuleTokenUseCase(
    private val apiClient: ApiClient,      // Primera dependencia
    private val repository: SessionRepository  // Segunda dependencia
) {
    suspend operator fun invoke(moduleId: String): Result<ModuleToken> {
        // Usar ambas dependencias
        val session = repository.getSession()
        val token = apiClient.post("/modules/$moduleId/token", session.jwt)
        return token
    }
}

// En Koin:
module {
    factory {
        GetModuleTokenUseCase(
            apiClient = get(),  // ✅ Koin resuelve ApiClient
            repository = get()  // ✅ Koin resuelve SessionRepository
        )
    }
}
```

---

## 🧪 Testing con Koin

### Usar Módulos de Test

```kotlin
// commonTest/features/session/SaveSessionUseCaseTest.kt

class SaveSessionUseCaseTest {
    
    @Before
    fun setup() {
        startKoin {
            modules(testModule) // Módulo solo para tests
        }
    }
    
    @After
    fun tearDown() {
        stopKoin() // Limpiar después de cada test
    }
    
    @Test
    fun `guardar sesión válida retorna Success`() = runTest {
        // Arrange
        val useCase: SaveSessionUseCase by inject() // Inyectar desde testModule
        val session = Session(jwt = "valid-token", userId = "123", email = "test@test.com")
        
        // Act
        val result = useCase(session)
        
        // Assert
        assertTrue(result is Result.Success)
    }
}

// Módulo de test con mocks
val testModule = module {
    single<SessionRepository> { MockSessionRepository() } // ✅ Mock en lugar de implementación real
    factory { SaveSessionUseCase(get()) }
}
```

---

## 📚 Recursos

- [Documentación Oficial de Koin](https://insert-koin.io/)
- [Koin for KMP](https://insert-koin.io/docs/reference/koin-mp/kmp)
- [Ejemplos de Koin](https://github.com/InsertKoinIO/koin-samples)

---

**TODO:**
- [ ] Agregar ejemplo con scopes
- [ ] Explicar qualifiers (named injection)
- [ ] Debugging avanzado de Koin
- [ ] Performance best practices

