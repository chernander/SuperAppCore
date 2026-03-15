# 🔗 Integración de Módulos Flutter

> **Última actualización:** 12-marzo-2026  
> **Estado:** 📝 Documento base - Se completará en Step 6

---

## 📌 Índice

- [Visión General](#visión-general)
- [Generar AAR de Flutter](#generar-aar-de-flutter)
- [Agregar AAR al Proyecto Android](#agregar-aar-al-proyecto-android)
- [Method Channels](#method-channels)
- [Flutter Engine Manager](#flutter-engine-manager)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Visión General

Este proyecto integra **módulos Flutter existentes** como pantallas completas dentro de la app nativa KMP.

**Arquitectura:**
```
┌─────────────────────────────────────┐
│   Super App Core (KMP + Compose)    │
│                                      │
│   ┌──────────────────────────────┐  │
│   │  Flutter Module: Login       │  │
│   │  - UI completa en Flutter    │  │
│   │  - Lógica de negocio propia  │  │
│   │  - Comunica via Method Ch.   │  │
│   └──────────────────────────────┘  │
│                                      │
│   ┌──────────────────────────────┐  │
│   │  Flutter Module: Otros...    │  │
│   └──────────────────────────────┘  │
└─────────────────────────────────────┘
```

**Puntos clave:**
- ✅ Los módulos Flutter son **independientes**
- ✅ Cada módulo tiene su propia **lógica de negocio**
- ✅ Comunicación **bidireccional** via Method Channels
- ✅ Comparten **Secure Storage** para tokens

---

## 📦 Generar AAR de Flutter

### Requisitos Previos

1. **FVM instalado** (si usas Flutter Version Management)
2. **Proyecto Flutter Bridge** configurado
3. **Flutter 3.32.4** (según especificación)

### Pasos para Generar AAR

```bash
# 1. Navega a tu proyecto Flutter Bridge
cd /ruta/a/tu/flutter_bridge_module

# 2. Asegúrate de estar en la versión correcta (si usas FVM)
fvm use 3.32.4

# 3. Limpia el proyecto
fvm flutter clean

# 4. Genera el AAR
fvm flutter build aar

# El output será algo como:
# ✓ Built build/host/outputs/repo/...
```

### Ubicación del AAR Generado

Después de ejecutar `flutter build aar`, encontrarás los archivos en:

```
flutter_bridge_module/
└── build/
    └── host/
        └── outputs/
            └── repo/
                └── com/
                    └── example/
                        └── flutter_bridge/
                            └── flutter_release/
                                └── 1.0/
                                    ├── flutter_release-1.0.aar
                                    └── flutter_release-1.0.pom
```

**Archivos importantes:**
- `flutter_release-1.0.aar` - Biblioteca compilada
- `flutter_release-1.0.pom` - Metadatos de dependencias

---

## 🔧 Agregar AAR al Proyecto Android

### Opción 1: Repositorio Maven Local

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // Agregar repositorio local del Flutter AAR
        maven {
            url = uri("/ruta/absoluta/a/flutter_bridge_module/build/host/outputs/repo")
        }
    }
}
```

```kotlin
// composeApp/build.gradle.kts
android {
    // ...
}

dependencies {
    // Agregar dependencia del Flutter module
    implementation("com.example.flutter_bridge:flutter_release:1.0")
    
    // Si hay múltiples módulos, agregar cada uno:
    // implementation("com.example.flutter_login:flutter_release:1.0")
    // implementation("com.example.flutter_payments:flutter_release:1.0")
}
```

### Opción 2: Copiar AAR Directamente (Alternativa)

```bash
# 1. Crear carpeta libs en composeApp
mkdir -p composeApp/libs

# 2. Copiar el AAR
cp /ruta/flutter_module/build/.../flutter_release-1.0.aar composeApp/libs/

# 3. En build.gradle.kts
dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
}
```

---

## 🔌 Method Channels

### ¿Qué es un Method Channel?

Un **Method Channel** es el mecanismo oficial de Flutter para **comunicación bidireccional** entre código nativo (Kotlin/Swift) y Flutter (Dart).

```
┌───────────────┐          Method Channel          ┌───────────────┐
│   Native      │  ◄──────────────────────────►    │    Flutter    │
│  (Kotlin)     │   "com.superapp/login"          │    (Dart)     │
└───────────────┘                                   └───────────────┘
```

### Contrato del Módulo Login

**TODO:** Este contrato se completará cuando integres el módulo real en Step 6.

**Información pendiente:**
- [ ] Nombre exacto del channel (ej: `"com.superapp/login"`)
- [ ] Métodos disponibles (ej: `"onLoginSuccess"`, `"onLoginError"`)
- [ ] Estructura del payload (Map con qué keys?)

**Placeholder del contrato esperado:**

```kotlin
// androidMain/flutter/LoginFlutterActivity.kt

class LoginFlutterActivity : FlutterActivity() {
    
    private lateinit var methodChannel: MethodChannel
    
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        
        // Crear channel con nombre acordado
        methodChannel = MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            "com.superapp/login" // TODO: Confirmar nombre
        )
        
        // Configurar listener
        methodChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "onLoginSuccess" -> {
                    // Recibir datos del login exitoso
                    val jwt = call.argument<String>("jwt")
                    val email = call.argument<String>("email")
                    val password = call.argument<String>("password")
                    
                    // TODO: Guardar sesión (Step 8)
                    handleLoginSuccess(jwt, email, password)
                    result.success(null)
                }
                
                "onLoginError" -> {
                    // Flutter maneja el error en UI
                    val errorMessage = call.argument<String>("message")
                    Log.e("LoginFlutter", "Error: $errorMessage")
                    result.success(null)
                }
                
                else -> {
                    result.notImplemented()
                }
            }
        }
    }
    
    private fun handleLoginSuccess(jwt: String?, email: String?, password: String?) {
        // TODO: Implementar en Step 8
        Log.d("LoginFlutter", "Login exitoso: $email")
        
        // Navegar a Home
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("DESTINATION", "HOME")
        startActivity(intent)
        finish()
    }
}
```

**Lado Dart (Flutter):**

```dart
// TODO: Compartir este código desde tu módulo Flutter
class LoginMethodChannel {
  static const MethodChannel _channel = MethodChannel('com.superapp/login');
  
  static Future<void> notifyLoginSuccess({
    required String jwt,
    required String email,
    required String password,
  }) async {
    await _channel.invokeMethod('onLoginSuccess', {
      'jwt': jwt,
      'email': email,
      'password': password,
    });
  }
  
  static Future<void> notifyLoginError(String message) async {
    await _channel.invokeMethod('onLoginError', {
      'message': message,
    });
  }
}
```

---

## 🚀 Flutter Engine Manager

### ¿Por qué un Engine Manager?

Crear un `FlutterEngine` es **costoso** (tiempo y memoria). El `FlutterEngineManager` es un **singleton** que:

- ✅ **Cachea** el engine para reutilizarlo
- ✅ **Precarga** el engine para navegación más rápida
- ✅ **Gestiona** el ciclo de vida del engine

### Implementación (se creará en Step 6)

```kotlin
// androidMain/flutter/FlutterEngineManager.kt

object FlutterEngineManager {
    
    private var flutterEngine: FlutterEngine? = null
    
    /**
     * Obtiene la instancia del FlutterEngine.
     * Si no existe, la crea y cachea.
     * 
     * @param context Context de la aplicación
     * @return FlutterEngine listo para usar
     */
    fun getEngine(context: Context): FlutterEngine {
        return flutterEngine ?: createEngine(context).also {
            flutterEngine = it
        }
    }
    
    private fun createEngine(context: Context): FlutterEngine {
        return FlutterEngine(context.applicationContext).apply {
            // Precargar Dart VM
            dartExecutor.executeDartEntrypoint(
                DartExecutor.DartEntrypoint.createDefault()
            )
        }
    }
    
    /**
     * Destruye el engine para liberar memoria.
     * Úsalo solo cuando sea necesario (ej: logout).
     */
    fun destroyEngine() {
        flutterEngine?.destroy()
        flutterEngine = null
    }
}
```

**Uso en Activities:**

```kotlin
class LoginFlutterActivity : FlutterActivity() {
    
    override fun provideFlutterEngine(context: Context): FlutterEngine {
        // Reutilizar engine cacheado
        return FlutterEngineManager.getEngine(context)
    }
    
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        // Configurar Method Channels aquí
    }
}
```

---

## 🛠️ Troubleshooting

### Error: "Unable to find FlutterActivity"

**Causa:** El AAR no está correctamente agregado al proyecto.

**Solución:**
```bash
# 1. Verificar que el AAR existe
ls /ruta/flutter_module/build/host/outputs/repo

# 2. Sync Gradle
./gradlew --refresh-dependencies

# 3. Limpiar y reconstruir
./gradlew clean
./gradlew build
```

---

### Error: "MethodChannel not found"

**Causa:** El nombre del channel en Kotlin no coincide con el de Dart.

**Solución:**
```kotlin
// Asegúrate de que los nombres sean EXACTAMENTE iguales
// Kotlin
MethodChannel(messenger, "com.superapp/login")

// Dart
const MethodChannel('com.superapp/login'); // ✅ Mismo nombre
```

---

### Error: "FlutterEngine already attached"

**Causa:** Estás intentando usar el mismo engine en múltiples Activities simultáneamente.

**Solución:**
```kotlin
// Destruir engine antes de crear uno nuevo
FlutterEngineManager.destroyEngine()
```

---

### El módulo Flutter no se ve (pantalla negra)

**Causa:** El Dart entrypoint no está configurado correctamente.

**Solución:**
```kotlin
override fun getDartEntrypointFunctionName(): String {
    return "mainLogin" // TODO: Confirmar nombre del entrypoint
}
```

---

## 📚 Recursos

- [Flutter Add-to-App Documentation](https://docs.flutter.dev/development/add-to-app)
- [Platform Channels](https://docs.flutter.dev/development/platform-integration/platform-channels)
- [FlutterActivity Documentation](https://api.flutter.dev/javadoc/io/flutter/embedding/android/FlutterActivity.html)

---

**TODO:**
- [ ] Agregar diagrama de secuencia de comunicación
- [ ] Documentar todos los Method Channels de los módulos
- [ ] Agregar guía de debugging con Flutter Inspector
- [ ] Configuración para iOS (cuando se implemente)

