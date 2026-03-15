# ⚙️ Setup Inicial del Proyecto

> **Última actualización:** 12-marzo-2026  
> **Estado:** 📝 Documento base

---

## 📌 Índice

- [Requisitos Previos](#requisitos-previos)
- [Instalación](#instalación)
- [Configuración](#configuración)
- [Verificación](#verificación)
- [Comandos Útiles](#comandos-útiles)

---

## 📋 Requisitos Previos

### Software Necesario

| Herramienta | Versión Mínima | Versión Recomendada | Verificar |
|-------------|----------------|---------------------|-----------|
| **Java JDK** | 17 | 17 | `java -version` |
| **Android Studio** | Hedgehog | Iguana o superior | - |
| **Kotlin** | 1.9.x | 1.9.24 | Incluido en proyecto |
| **Gradle** | 8.0+ | 8.2+ | `./gradlew --version` |
| **Flutter SDK** | 3.32.4 | 3.32.4 | `flutter --version` |
| **FVM** (opcional) | 3.0+ | Última | `fvm --version` |
| **Xcode** (macOS) | 15.0+ | Última | `xcodebuild -version` |

### Plugins de Android Studio

- ✅ **Kotlin Multiplatform Mobile** (KMM)
- ✅ **Flutter**
- ✅ **Dart**
- ✅ **Compose Multiplatform IDE Support**

**Instalar plugins:**
1. Android Studio → Settings/Preferences
2. Plugins → Marketplace
3. Buscar e instalar cada uno
4. Reiniciar IDE

---

## 🚀 Instalación

### 1. Clonar el Repositorio

```bash
# TODO: Actualizar con URL real del repositorio
git clone https://github.com/tu-org/superappcore.git
cd superappcore
```

### 2. Configurar Variables de Entorno

Crear archivo `local.properties` en la raíz del proyecto:

```properties
# Ruta del SDK de Android
sdk.dir=/Users/TUUSUARIO/Library/Android/sdk

# Ruta del Flutter SDK (si usas FVM)
flutter.sdk=/Users/TUUSUARIO/fvm/versions/3.32.4

# Ruta del repositorio Maven local del Flutter AAR
flutter.repo=/ruta/absoluta/a/flutter_bridge_module/build/host/outputs/repo
```

### 3. Sincronizar Gradle

```bash
# Dar permisos de ejecución
chmod +x gradlew

# Sincronizar dependencias
./gradlew --refresh-dependencies

# Primera build (puede tomar varios minutos)
./gradlew build
```

---

## 🔧 Configuración

### Configurar Signing (Firma de la App)

Para desarrollo, usa **debug keystore** (ya incluido en Android).

Para producción:

1. Generar keystore:
```bash
keytool -genkey -v -keystore superapp-release.keystore \
  -alias superapp \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

2. Crear `keystore.properties` en la raíz:
```properties
storeFile=../superapp-release.keystore
storePassword=TU_PASSWORD
keyAlias=superapp
keyPassword=TU_PASSWORD
```

3. **NO** commitear este archivo (ya está en `.gitignore`)

---

### Configurar Módulos Flutter

Ver guía completa en [`FLUTTER_INTEGRATION.md`](FLUTTER_INTEGRATION.md)

**Resumen:**
1. Generar AAR del módulo Flutter
2. Agregar repositorio Maven en `settings.gradle.kts`
3. Agregar dependencia en `composeApp/build.gradle.kts`
4. Sync Gradle

---

## ✅ Verificación

### 1. Build exitoso

```bash
./gradlew assembleDebug
```

**Esperado:** Build SUCCESS sin errores

---

### 2. Tests unitarios pasan

```bash
./gradlew testDebugUnitTest
```

**Esperado:** Todos los tests pasan (cuando estén implementados)

---

### 3. App se instala en emulador

```bash
# Iniciar emulador
emulator -avd Pixel_7_API_34

# Instalar app
./gradlew installDebug

# Verificar instalación
adb shell pm list packages | grep liverpool
```

**Esperado:** `chr.liverpool.superappcore` aparece en la lista

---

### 4. Generar framework iOS (macOS)

```bash
./gradlew linkDebugFrameworkIosSimulatorArm64
```

**Esperado:** Framework generado en `composeApp/build/bin/iosSimulatorArm64/debugFramework/`

---

## 🛠️ Comandos Útiles

### Gradle

```bash
# Limpiar proyecto
./gradlew clean

# Build completo
./gradlew build

# Build solo Android
./gradlew :composeApp:assembleDebug

# Instalar en dispositivo
./gradlew installDebug

# Desinstalar
./gradlew uninstallDebug

# Ver tareas disponibles
./gradlew tasks

# Ver dependencias
./gradlew :composeApp:dependencies
```

---

### Testing

```bash
# Tests unitarios
./gradlew test

# Tests Android
./gradlew connectedAndroidTest

# Test con coverage (cuando se configure)
./gradlew jacocoTestReport

# Test específico
./gradlew :composeApp:testDebugUnitTest --tests "SessionRepositoryTest"
```

---

### iOS (desde macOS)

```bash
# Generar framework debug
./gradlew linkDebugFrameworkIosSimulatorArm64

# Generar framework release
./gradlew linkReleaseFrameworkIosArm64

# Abrir Xcode project (cuando se cree)
open iosApp/iosApp.xcworkspace
```

---

### Flutter

```bash
# Generar AAR
cd /ruta/flutter_module
fvm flutter build aar

# Ver versión
fvm flutter --version

# Doctor (verificar instalación)
fvm flutter doctor
```

---

## 🐛 Troubleshooting

### Error: "SDK location not found"

**Solución:** Crear `local.properties` con la ruta del Android SDK

---

### Error: "Unsupported class file major version"

**Causa:** Versión incorrecta de Java

**Solución:**
```bash
# Verificar versión actual
java -version

# Si no es Java 17, cambiar:
# macOS (con SDKMAN)
sdk use java 17.0.x

# O configurar en Android Studio:
# Settings → Build Tools → Gradle → Gradle JDK → 17
```

---

### Error: "Flutter SDK not found"

**Solución:** Agregar `flutter.sdk` en `local.properties`

---

### Build muy lento

**Solución:** Aumentar memoria para Gradle

```properties
# gradle.properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m
org.gradle.parallel=true
org.gradle.caching=true
```

---

## 📚 Documentos Relacionados

- [`ARCHITECTURE.md`](ARCHITECTURE.md) - Arquitectura del proyecto
- [`FLUTTER_INTEGRATION.md`](FLUTTER_INTEGRATION.md) - Integración Flutter
- [`KOIN_GUIDE.md`](KOIN_GUIDE.md) - Guía de inyección de dependencias

---

**TODO:**
- [ ] Agregar configuración de CI/CD
- [ ] Configuración de ProGuard/R8
- [ ] Setup de Firebase (si se usa)
- [ ] Configuración de analytics

