import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)  // ← Cambiado a Library
    alias(libs.plugins.kotlinSerialization)
    id("maven-publish")
}

group = "chr.liverpool"
version = "1.0.0"
val xcFramework = XCFramework("SuperAppCore")

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
        publishLibraryVariants("release", "debug")
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "SuperAppCore"
            isStatic = true
            xcFramework.add(this)
        }
    }

    sourceSets {
        // ═══════════════════════════════════════
        // COMMON MAIN - Código compartido
        // ═══════════════════════════════════════
        commonMain.dependencies {
            // Koin - Dependency Injection
            implementation(libs.koin.core)

            // Ktor - Networking
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.auth)

            // Kotlinx - Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // Kotlinx - Serialization
            implementation(libs.kotlinx.serialization.json)

            // Kotlinx - DateTime
            implementation(libs.kotlinx.datetime)
        }

        // ═══════════════════════════════════════
        // ANDROID MAIN - Específico Android
        // ═══════════════════════════════════════
        androidMain.dependencies {
            // Ktor Android
            implementation(libs.ktor.client.okhttp)

            // Coroutines Android
            implementation(libs.kotlinx.coroutines.android)

            // Security (EncryptedSharedPreferences)
            implementation(libs.androidx.security.crypto)
        }

        // ═══════════════════════════════════════
        // IOS MAIN - Específico iOS
        // ═══════════════════════════════════════
        iosMain.dependencies {
            // Ktor iOS
            implementation(libs.ktor.client.darwin)
        }

        // ═══════════════════════════════════════
        // COMMON TEST - Tests compartidos
        // ═══════════════════════════════════════
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
            implementation(libs.ktor.client.mock)
        }

        // ═══════════════════════════════════════
        // ANDROID UNIT TEST - Tests Android
        // ═══════════════════════════════════════
        val androidUnitTest by getting {
            dependencies {
                implementation(libs.junit)
                implementation(libs.mockk.android)
                implementation(libs.kotlinx.coroutines.test)
                implementation(libs.turbine)
            }
        }
    }
}

android {
    namespace = "chr.liverpool.superappcore"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        // NO targetSdk ni applicationId (porque es library)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}