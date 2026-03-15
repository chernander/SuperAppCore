# 🚀 Super App Core - KMP + Flutter Integration

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-blue.svg)](https://kotlinlang.org)
[![KMP](https://img.shields.io/badge/Kotlin%20Multiplatform-1.9.24-purple.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Flutter](https://img.shields.io/badge/Flutter-3.32.4-blue.svg)](https://flutter.dev)

Aplicación híbrida moderna que combina **Kotlin Multiplatform (KMP)** para lógica de negocio compartida con módulos **Flutter** integrados mediante Method Channels.

---

## 📋 Descripción

Super App Core es una arquitectura híbrida que permite:
- ✅ Compartir lógica de negocio entre Android e iOS usando KMP
- ✅ Integrar módulos Flutter existentes como pantallas completas
- ✅ UI nativa con Jetpack Compose (Android) y SwiftUI (iOS)
- ✅ Comunicación bidireccional Flutter ↔ Native mediante Method Channels
- ✅ Gestión centralizada de sesión con Secure Storage compartido

---

## 🏗️ Arquitectura

### Clean Architecture + Feature-First

```
composeApp/src/
├── commonMain/         # Lógica compartida (Domain + Data)
│   ├── core/          # Componentes base (networking, storage, DI)
│   └── features/      # Features organizadas por dominio
├── androidMain/        # UI Android (Compose) + integraciones
├── iosMain/           # Implementaciones iOS
└── commonTest/        # Tests compartidos
```

### Stack Tecnológico

**Backend/Lógica:**
- Kotlin Multiplatform 1.9.24
- Kotlinx Coroutines 1.10.1
- Kotlinx Serialization 1.8.0
- Ktor Client 3.0.3
- Koin 4.0.1 (Inyección de Dependencias)

**UI Android:**
- Jetpack Compose Multiplatform 1.10.0
- Material Design 3

**Testing:**
- Mockk 1.13.13
- Turbine 1.2.0
- Kotlin Test

---

## 🚀 Quick Start

### Requisitos Previos

- Java JDK 17
- Android Studio Iguana o superior
- Kotlin 2.3.0
- Flutter 3.32.4 (con FVM recomendado)

### Instalación

1. **Clonar el repositorio:**
```bash
git clone https://github.com/TU_USUARIO/SuperAppCore.git
cd SuperAppCore
```

2. **Configurar `local.properties`:**
```properties
sdk.dir=/ruta/a/tu/android/sdk
```

3. **Build:**
```bash
./gradlew build
```

4. **Run:**
```bash
./gradlew installDebug
```

---

## 📚 Documentación

Toda la documentación está en [`docs/`](docs/):

- [ARCHITECTURE.md](docs/ARCHITECTURE.md) - Clean Architecture y capas
- [SETUP.md](docs/SETUP.md) - Guía de instalación
- [KOIN_GUIDE.md](docs/KOIN_GUIDE.md) - Inyección de dependencias
- [FLUTTER_INTEGRATION.md](docs/FLUTTER_INTEGRATION.md) - Integración Flutter
- [PROJECT_PLAN.md](PROJECT_PLAN.md) - Plan de implementación

---

## 🎯 Features

- [x] Estructura Clean Architecture
- [x] Configuración de dependencias
- [ ] Modelos base (Result, AppError, Constants)
- [ ] Secure Storage (Android/iOS)
- [ ] Integración Flutter Login
- [ ] Gestión de sesión
- [ ] Tests unitarios

---

## 📄 Licencia

MIT License - Ver [LICENSE](LICENSE) para más detalles.

---

**Estado:** 🟢 En Desarrollo Activo  
**Última Actualización:** 14-marzo-2026
