# 🚀 Super App Core - Monorepo KMP + Compose + SwiftUI + Flutter

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-blue.svg)](https://kotlinlang.org)
[![KMP](https://img.shields.io/badge/Kotlin%20Multiplatform-2.0.20-purple.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Flutter](https://img.shields.io/badge/Flutter-3.32.4-blue.svg)](https://flutter.dev)
[![AGP](https://img.shields.io/badge/Android%20Gradle-8.5.0-green.svg)](https://developer.android.com/build)

Monorepo de Super App con **Kotlin Multiplatform (KMP)** para lógica compartida, apps nativas en **Compose** (Android) y **SwiftUI** (iOS), e integración de módulos **Flutter** mediante Method Channels.

---

## 📋 Descripción

Super App Core es una arquitectura de monorepo que permite:
- ✅ **Lógica compartida** entre Android e iOS usando KMP
- ✅ **UI nativa** con Jetpack Compose (Android) y SwiftUI (iOS)
- ✅ **Integración Flutter** para módulos legacy como pantallas completas
- ✅ **Comunicación bidireccional** Flutter ↔ Native mediante Method Channels
- ✅ **Secure Storage compartido** (EncryptedSharedPreferences / Keychain)
---

## 🏗️ Estructura del Monorepo

SuperAppCore/
├── superapp-core-kmp/       # 📦 KMP Library (lógica compartida)
│   └── composeApp/          # Código compartido (domain + data)
├── superapp-compose/        # 🤖 Android App (Jetpack Compose)
├── superapp-swiftui/        # 🍎 iOS App (SwiftUI)
├── docs/                    # 📚 Documentación
└── PROJECT_PLAN.md          # 📋 Plan de implementación

### 📦 **superapp-core-kmp** (KMP Library)

Librería compartida con lógica de negocio:

composeApp/src/
├── commonMain/              # Código compartido (expect)
│   ├── core/
│   │   ├── storage/        # SecureStorage (expect/actual)
│   │   ├── network/        # HTTP client (Ktor)
│   │   └── utils/          # Constants, extensions
│   └── features/           # Features por dominio
│       └── session/        # Gestión de sesión
│           ├── domain/     # Use cases, repositories
│           └── data/       # Implementaciones
├── androidMain/            # Implementaciones Android (actual)
│   └── core/storage/       # AndroidSecureStorage
└── iosMain/                # Implementaciones iOS (actual)
└── core/storage/       # IOSSecureStorage (TODO Fase 2)

---

## 🛠️ Stack Tecnológico

### Backend/Lógica (KMP)
- **Kotlin:** 2.0.20
- **Coroutines:** 1.9.0
- **Serialization:** 1.7.3
- **Ktor Client:** 3.0.3
- **Koin:** 4.0.1 (DI)

### UI
- **Android:** Jetpack Compose + Material 3
- **iOS:** SwiftUI (Fase 2)
- **Flutter:** 3.32.4 (módulos integrados)

### Storage
- **Android:** EncryptedSharedPreferences
- **iOS:** Keychain (Fase 2)

### Testing
- Mockk 1.13.14
- Turbine 1.2.0
- Kotlin Test

---

## 🚀 Quick Start

### Requisitos Previos

- **Java JDK:** 17
- **Android Studio:** Iguana o superior
- **Kotlin:** 2.0.20
- **Gradle:** 9.3.1
- **Flutter:** 3.32.4 (opcional, para módulos Flutter)

### Instalación

**1. Clonar el repositorio:**

git clone https://github.com/chernander/SuperAppCore.git
cd SuperAppCore

**2. Build de KMP Library:**

cd superapp-core-kmp
./gradlew clean build

**3. Build de Android App (próximamente):**

cd superapp-compose
./gradlew assembleDebug

---

## 📚 Documentación

Toda la documentación está en docs/:

- ARCHITECTURE.md - Clean Architecture y capas
- SETUP.md - Guía de instalación detallada
- KOIN_GUIDE.md - Inyección de dependencias
- FLUTTER_INTEGRATION.md - Integración Flutter
- PROJECT_PLAN.md - Plan de implementación Fase 1 (POC)

---

## 🎯 Roadmap

### ✅ Fase 0: Setup (COMPLETADO)
- [x] Estructura de monorepo (3 proyectos separados)
- [x] Configuración KMP Library
- [x] Build system funcional
- [x] Documentación base

### 🚧 Fase 1: POC (EN PROGRESO)
- [x] SecureStorage (expect/actual) - Android implementado
- [x] Constants y modelos base
- [x] SaveSessionUseCase básico
- [ ] Android App básica (Compose)
- [ ] Integración Flutter Login
- [ ] Tests unitarios básicos

### 📅 Fase 2: Producción (PENDIENTE)
- [ ] iOS SecureStorage (Keychain)
- [ ] Manejo robusto de errores (Result<T>)
- [ ] Logging y analytics
- [ ] CI/CD pipeline
- [ ] Tests de integración

---

## 🧪 Testing

**Ejecutar tests del KMP:**

cd superapp-core-kmp
./gradlew test

**Cobertura de código:**

./gradlew koverHtmlReport

---

## 🤝 Contribución

1. Fork el repositorio
2. Crea una rama feature (git checkout -b feature/amazing-feature)
3. Commit tus cambios (git commit -m 'Add amazing feature')
4. Push a la rama (git push origin feature/amazing-feature)
5. Abre un Pull Request

---

## 📄 Licencia

MIT License - Ver LICENSE para más detalles.

---

## 👥 Equipo

- **Lead Developer:** @chernander
- **Arquitectura:** Clean Architecture + KMP
- **Status:** 🟢 En Desarrollo Activo

---

**Última Actualización:** 17-marzo-2026  
**Versión:** 0.1.0-POC