# 🏗️ Arquitectura del Proyecto

> **Última actualización:** 12-marzo-2026  
> **Estado:** 📝 Documento base - Se actualizará durante implementación

---

## 📌 Índice

- [Visión General](#visión-general)
- [Clean Architecture](#clean-architecture)
- [Feature-First Structure](#feature-first-structure)
- [Capas del Sistema](#capas-del-sistema)
- [Flujo de Datos](#flujo-de-datos)
- [Principios SOLID](#principios-solid)

---

## 🎯 Visión General

Este proyecto utiliza **Clean Architecture** con estructura **Feature-First** para garantizar:

- ✅ **Separación de responsabilidades** - Cada capa tiene un propósito único
- ✅ **Independencia de frameworks** - La lógica de negocio no depende de Android/iOS
- ✅ **Testabilidad** - Cada componente puede probarse de forma aislada
- ✅ **Escalabilidad** - Fácil agregar nuevas features sin afectar las existentes
- ✅ **Mantenibilidad** - Código organizado y fácil de entender

---

## 🧱 Clean Architecture

### Las 3 Capas Principales

```
┌─────────────────────────────────────────────┐
│         PRESENTATION LAYER                  │
│   (UI, ViewModels, Compose, SwiftUI)       │
│   - Solo en androidMain/iosMain            │
│   - Depende de Domain                       │
└────────────┬────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────┐
│         DOMAIN LAYER                        │
│   (Entities, UseCases, Repositories)        │
│   - En commonMain (compartida)              │
│   - NO depende de nada más                  │
│   - Define contratos (interfaces)           │
└────────────┬────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────┐
│         DATA LAYER                          │
│   (RepositoryImpl, DataSources, DTOs)       │
│   - En commonMain (compartida)              │
│   - Implementa contratos de Domain          │
│   - Depende de Domain                       │
└─────────────────────────────────────────────┘
```

### Regla de Dependencias

> **"Las dependencias siempre apuntan hacia adentro"**

- ❌ **Domain NO puede** depender de Data ni Presentation
- ✅ **Data SÍ puede** depender de Domain
- ✅ **Presentation SÍ puede** depender de Domain

**Ejemplo:**
```kotlin
// ❌ INCORRECTO - Domain depende de implementación
// domain/repository/SessionRepository.kt
interface SessionRepository {
    fun saveWithEncryptedPreferences(session: Session) // ❌ Menciona implementación
}

// ✅ CORRECTO - Domain es abstracto
// domain/repository/SessionRepository.kt
interface SessionRepository {
    suspend fun saveSession(session: Session): Result<Unit> // ✅ Abstracto
}
```

---

## 🗂️ Feature-First Structure

### ¿Por qué Feature-First?

En lugar de organizar por **capas técnicas** (data/, domain/, presentation/), organizamos por **features de negocio**:

```
features/
├── session/      # Todo relacionado a gestión de sesión
│   ├── domain/
│   ├── data/
│   └── presentation/
├── home/         # Todo relacionado a pantalla principal
└── modules/      # Todo relacionado a módulos Flutter
```

**Ventajas:**
- ✅ Todo el código de una feature está junto
- ✅ Fácil encontrar y modificar funcionalidades
- ✅ Equipos pueden trabajar en features separadas sin conflictos
- ✅ Fácil extraer una feature a un módulo/biblioteca separada

---

## 📦 Capas del Sistema

### 1. **Domain Layer** (Capa de Dominio)

**Ubicación:** `commonMain/features/{feature}/domain/`

**Responsabilidades:**
- Definir **entidades** (modelos de negocio puros)
- Definir **casos de uso** (acciones que el usuario puede realizar)
- Definir **contratos** de repositorios (interfaces)

**Características:**
- ✅ **100% Kotlin puro** - Sin dependencias de Android/iOS
- ✅ **Compartida** - Funciona en todas las plataformas
- ✅ **Testable** - Solo lógica, fácil de probar

**Ejemplo:**
```kotlin
// domain/models/Session.kt
data class Session(
    val jwt: String,
    val userId: String,
    val email: String
)

// domain/repository/SessionRepository.kt
interface SessionRepository {
    suspend fun saveSession(session: Session): Result<Unit>
    suspend fun getSession(): Result<Session?>
}

// domain/usecases/SaveSessionUseCase.kt
class SaveSessionUseCase(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(session: Session): Result<Unit> {
        // Validaciones de negocio
        if (session.jwt.isBlank()) {
            return Result.Error(ValidationError("JWT no puede estar vacío"))
        }
        return repository.saveSession(session)
    }
}
```

---

### 2. **Data Layer** (Capa de Datos)

**Ubicación:** `commonMain/features/{feature}/data/`

**Responsabilidades:**
- **Implementar** los contratos (interfaces) definidos en Domain
- Manejar **fuentes de datos** (API, base de datos, storage)
- Transformar **DTOs** (Data Transfer Objects) a **Entities**

**Características:**
- ✅ Implementa repositorios
- ✅ Maneja detalles técnicos (HTTP, SQL, archivos)
- ✅ Transforma datos externos a modelos de dominio

**Ejemplo:**
```kotlin
// data/SessionRepositoryImpl.kt
class SessionRepositoryImpl(
    private val secureStorage: SecureStorage
) : SessionRepository {
    
    override suspend fun saveSession(session: Session): Result<Unit> {
        return try {
            val json = Json.encodeToString(session)
            secureStorage.save("SESSION", json)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(StorageError(e.message))
        }
    }
    
    override suspend fun getSession(): Result<Session?> {
        val json = secureStorage.get("SESSION")
        return if (json != null) {
            val session = Json.decodeFromString<Session>(json)
            Result.Success(session)
        } else {
            Result.Success(null)
        }
    }
}
```

---

### 3. **Presentation Layer** (Capa de Presentación)

**Ubicación:** `androidMain/features/{feature}/presentation/` (o `iosMain/`)

**Responsabilidades:**
- Mostrar **UI** al usuario (Compose, SwiftUI)
- Manejar **eventos** del usuario (clicks, inputs)
- Observar **estado** y actualizar UI

**Características:**
- ✅ Específica de cada plataforma
- ✅ Usa ViewModels (Android) o ObservableObjects (iOS)
- ✅ Reactiva (StateFlow, Combine)

**Ejemplo Android:**
```kotlin
// androidMain/features/home/HomeViewModel.kt
class HomeViewModel(
    private val getModulesUseCase: GetModulesUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state.asStateFlow()
    
    fun loadModules() {
        viewModelScope.launch {
            _state.value = HomeState.Loading
            when (val result = getModulesUseCase()) {
                is Result.Success -> {
                    _state.value = HomeState.Success(result.data)
                }
                is Result.Error -> {
                    _state.value = HomeState.Error(result.error.message)
                }
            }
        }
    }
}

// androidMain/features/home/HomeScreen.kt
@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    
    when (state) {
        is HomeState.Loading -> LoadingIndicator()
        is HomeState.Success -> ModulesGrid(modules = state.modules)
        is HomeState.Error -> ErrorMessage(message = state.message)
    }
}
```

---

## 🔄 Flujo de Datos

### Ejemplo: Guardar Sesión después de Login

```
Usuario toca "Login" en Flutter Module
           │
           ▼
┌──────────────────────────────┐
│  LoginFlutterActivity        │ ◄── Presentation (Android)
│  - Recibe callback           │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  SaveSessionUseCase          │ ◄── Domain (Compartido)
│  - Valida datos              │
│  - Aplica reglas de negocio  │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  SessionRepository           │ ◄── Domain (Interface)
│  (contrato abstracto)        │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  SessionRepositoryImpl       │ ◄── Data (Implementación)
│  - Serializa a JSON          │
│  - Usa SecureStorage         │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  AndroidSecureStorage        │ ◄── Data (Android específico)
│  - EncryptedSharedPreferences│
└──────────────────────────────┘
```

**Flujo inverso (leer sesión):**
```
AndroidSecureStorage → SessionRepositoryImpl → CheckSessionUseCase → SplashViewModel → SplashScreen
```

---

## 🎯 Principios SOLID

### **S - Single Responsibility Principle**
> Cada clase tiene una sola razón para cambiar

```kotlin
// ✅ CORRECTO - Una responsabilidad
class SaveSessionUseCase(private val repository: SessionRepository) {
    suspend operator fun invoke(session: Session) = repository.saveSession(session)
}

// ❌ INCORRECTO - Múltiples responsabilidades
class SessionManager {
    fun saveSession() { }
    fun validateJWT() { }
    fun makeHttpRequest() { } // ❌ No debería estar aquí
    fun showErrorDialog() { }  // ❌ Esto es UI
}
```

### **O - Open/Closed Principle**
> Abierto para extensión, cerrado para modificación

```kotlin
// ✅ CORRECTO - Usa sealed class, fácil extender
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: AppError) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
```

### **L - Liskov Substitution Principle**
> Los subtipos deben ser sustituibles por sus tipos base

```kotlin
// ✅ CORRECTO - Cualquier SessionRepository funciona igual
interface SessionRepository {
    suspend fun saveSession(session: Session): Result<Unit>
}

class SessionRepositoryImpl(...) : SessionRepository { }
class MockSessionRepository(...) : SessionRepository { }
// Ambos se usan igual, son intercambiables
```

### **I - Interface Segregation Principle**
> Muchas interfaces específicas mejor que una general

```kotlin
// ✅ CORRECTO - Interfaces pequeñas y específicas
interface SessionReader {
    suspend fun getSession(): Result<Session?>
}

interface SessionWriter {
    suspend fun saveSession(session: Session): Result<Unit>
}

// ❌ INCORRECTO - Interface muy grande
interface SessionManager {
    fun saveSession()
    fun deleteSession()
    fun validateSession()
    fun encryptSession()
    fun uploadSession()
    fun downloadSession()
    // ... 20 métodos más
}
```

### **D - Dependency Inversion Principle**
> Depender de abstracciones, no de implementaciones

```kotlin
// ✅ CORRECTO - Depende de abstracción (interface)
class SaveSessionUseCase(
    private val repository: SessionRepository // ✅ Interface
) { }

// ❌ INCORRECTO - Depende de implementación concreta
class SaveSessionUseCase(
    private val repository: SessionRepositoryImpl // ❌ Clase concreta
) { }
```

---

## 📚 Recursos Adicionales

- [Clean Architecture - Uncle Bob](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Kotlin Multiplatform Docs](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Architecture](https://developer.android.com/jetpack/compose/architecture)

---

**TODO:**
- [ ] Agregar diagramas de secuencia detallados
- [ ] Ejemplos de cada capa con código real del proyecto
- [ ] Guía de cuándo usar cada patrón
- [ ] Antipatrones comunes a evitar
