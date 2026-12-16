plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
}

kotlin {
    jvmToolchain(21)

    androidLibrary {
        namespace = "com.easyslicer.shared"
        compileSdk = 36
        minSdk = 24

        // Necesario para que Compose Resources (strings, fuentes) se empaquete en el APK.
        androidResources {
            enable = true
        }
    }

    // Target JVM exclusivo para ejecutar los tests (JUnit5 + MockK + Turbine + Compose UI Test)
    // sin emulador. No se distribuye ni tiene contenedor de app.
    jvm("desktop")

    // iOS: targets DECLARADOS con stub (ver iosMain). Falta el contenedor Xcode.
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.material.icons.core)
            api(libs.compose.material3)
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)

            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.compose)
        }

        // Los tests corren en JVM (JUnit5 + MockK + Turbine): cubren el código común.
        val desktopTest by getting {
            dependencies {
                implementation(libs.junit5.api)
                implementation(libs.junit5.params)
                runtimeOnly(libs.junit5.engine)
                implementation(libs.mockk)
                implementation(libs.turbine)
                implementation(libs.kotlinx.coroutines.test)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(project.dependencies.platform(libs.koin.bom))
                implementation(libs.koin.test)
                implementation(libs.koin.test.junit5)
                implementation(libs.compose.ui.test)
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.easyslicer.resources"
    publicResClass = false
    generateResClass = auto
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
