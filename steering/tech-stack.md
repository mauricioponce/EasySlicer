---
inclusion: always
---

# Stack Técnico — Easy Slicer

> Fuente de verdad de versiones: `gradle/libs.versions.toml`. Este documento lo refleja.

## Lenguaje y build
- Kotlin `2.4.0` · Android Gradle Plugin `8.13.0` · Gradle `8.14` · JDK `21`
- Plugin KMP para Android: `com.android.kotlin.multiplatform.library`

## UI y presentación
- Compose Multiplatform `1.10.3` · Material3 (CMP) `1.9.0`
- Patrón: **MVI** (State / Intent) + UDF
- Lifecycle multiplataforma `2.9.6` (`org.jetbrains.androidx.lifecycle`)
- Recursos: Compose Resources (strings `en`/`es`, fuentes empaquetadas)
- Fuentes (SIL OFL, ver `design/OFL-fonts.txt`): Outfit, Hanken Grotesk, JetBrains Mono

## Cámara (solo Android)
- CameraX `1.7.0`: `camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-compose`
  (`CameraXViewfinder`), linterna con `cameraControl.enableTorch`

## Asincronía
- Coroutines `1.10.2` · `Flow`/`StateFlow` · `DispatcherProvider` inyectable

## Inyección de dependencias
- Koin BOM `4.2.0` (`koin-core`, `koin-compose`, `koin-compose-viewmodel`)

## Testing (JVM, `desktopTest`)
- JUnit5 `5.11.3` · MockK `1.13.13` · Turbine `1.2.0` · coroutines-test `1.10.2`
- Compose UI Test (CMP `1.10.3`) sobre desktop
- E2E: **Maestro** (flows YAML en `e2e/`, los define el QA)

## Versiones: revisión del Arquitecto
Se confirmó con búsqueda web que existen versiones más nuevas (Compose Multiplatform 1.13.0,
Kotlin 2.5.0). Se **mantiene** el conjunto Kotlin 2.4.0 / CMP 1.10.3 / AGP 8.13.0 /
Gradle 8.14 porque es el combo ya validado en este repositorio; subirlo es un bump aparte.
CameraX 1.7.0 es la última estable.

## Restringido / prohibido
- Mockito (usar MockK). `Dispatchers.*` hardcodeados. APIs de Android en `commonMain`.

## Reglas sobre el version catalog (MUST)
- **M1** Toda versión en `gradle/libs.versions.toml`. **M2** Versiones fijadas, sin rangos.
- **M3** Agregar o subir una dependencia requiere aprobación del Arquitecto y se refleja aquí.
