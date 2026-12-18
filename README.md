# Easy Slicer

[English](README.en.md) | **Español**

Easy Slicer es una app Kotlin Multiplatform con Compose Multiplatform que ayuda a dividir una base
(pastel, pizza, bandeja) en porciones iguales. Muestra la cámara en vivo y superpone una guía
segmentada que divide lo enfocado en 2 a 16 partes.

Diseño de referencia: `design/ar_camera.html`.

## Funciones

- **Forma de la guía:** redonda, triangular, ovalada o cuadrada. Redonda y ovalada se dividen en radios desde
  el centro. La triangular (equilátera) se divide en porciones de igual área con cortes desde el
  centro. La cuadrada se divide en una cuadrícula.
- **Número de porciones:** de 2 a 16, con botones −/+, campo numérico y atajos 3, 5, 7 y 13.
  El valor siempre se ajusta a ese rango.
- **Rotación:** giro de la guía en pasos de ±15°.
- **Estilo de línea:** tres grosores (delgado por defecto, medio y grueso) y tres colores (oscuro
  por defecto, blanco y amarillo) para que la guía se distinga del fondo.
- **Reiniciar:** devuelve forma, porciones, rotación, grosor y color a sus valores por defecto.
- **Linterna:** se activa desde la cabecera cuando el dispositivo la tiene.
- **Información en pantalla:** el subtítulo indica los grados por porción o el tamaño de la
  cuadrícula, y una píldora de estado muestra el número de porciones.
- **Tema claro y oscuro**, y textos en inglés y español.

## Estado por plataforma

| Plataforma | Estado |
|------------|--------|
| Android | Funcional y probado en dispositivo (CameraX, linterna, permiso de cámara) |
| iOS | Declarado, con stub `expect/actual`. Sin contenedor Xcode, no verificado |
| Desktop (JVM) | Solo para ejecutar tests. No es una app distribuible |

## Requisitos

- JDK 21 (el proyecto usa `jvmToolchain(21)`).
- Android SDK con `compileSdk` 36. La app admite desde Android 7.0 (`minSdk` 24).
- Un dispositivo o emulador Android para ejecutar la app.
- Maestro, solo si quieres correr las pruebas E2E.

## Cómo construir y ejecutar

```bash
cp local.properties.sample local.properties   # ajusta sdk.dir a tu Android SDK
./gradlew :shared:desktopTest                 # tests unitarios y de UI (JUnit 5, Turbine, Compose UI Test)
./gradlew :androidApp:assembleDebug           # APK en androidApp/build/outputs/apk/debug/
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

`local.properties` no se versiona.

### Pruebas E2E

Con un emulador o dispositivo conectado:

```bash
maestro test e2e/slicer/
```

Los flujos están en `e2e/slicer/` (`slice-guide.yaml` y `camera-permission-denied.yaml`).

## Arquitectura

El proyecto tiene dos módulos Gradle:

- `:shared`: código Kotlin Multiplatform con dominio, presentación y UI compartida.
- `:androidApp`: contenedor Android (Activity, Application y manifest).

Dentro de `:shared`:

```
shared/src/
├── commonMain/     Dominio, MVI, UI Compose, tema, DI y recursos (strings, fuentes)
├── androidMain/    Cámara (CameraX), linterna y permiso de cámara
├── iosMain/        Stub de cámara y permiso
├── desktopMain/    Stub de cámara para ejecutar la UI en JVM
└── desktopTest/    Tests (JUnit 5, MockK, Turbine, Compose UI Test)
```

Código de la feature en `commonMain/kotlin/com/easyslicer/feature/slicer/`:

| Capa | Contenido |
|------|-----------|
| `domain` | Lógica pura sin dependencias de UI: `SlicerConfig`, `BuildGuideGeometry`, `DescribeGuide`, `ClampSlices`, `RotateGuide` |
| `presentation` | `SlicerViewModel` (MVI con un reducer determinista), `SlicerState`, `SlicerIntent` y `SlicerScreen` |
| `presentation/components` | `Viewfinder`, `GuideOverlay` y controles (selectores de forma, porciones, grosor y color) |
| `presentation/camera` | Vista previa y permiso de cámara tras `expect/actual` |
| `di` | Módulo Koin de la feature |

Flujo de datos: la pantalla emite un `SlicerIntent`, el `SlicerViewModel` lo reduce a un nuevo
`SlicerState` (configuración, geometría y resumen) y la UI lo pinta. La geometría se calcula
normalizada y sin rotar. La rotación se aplica al dibujar.

## Stack

- Kotlin 2.4
- Compose Multiplatform 1.10 y Material 3
- Koin (inyección de dependencias)
- CameraX (Android)
- Kotlin Coroutines
- Lifecycle ViewModel multiplataforma
- Gradle con Android Gradle Plugin 8.13
- Tests: JUnit 5, MockK, Turbine y Compose UI Test
- Cobertura: Kover
- E2E: Maestro

Las versiones están en `gradle/libs.versions.toml`.

## Cobertura de tests

Los tests corren en JVM (`desktopTest`) y la cobertura se mide con Kover:

```bash
./gradlew :shared:koverHtmlReport   # shared/build/reports/kover/html/index.html
./gradlew :shared:koverXmlReport    # shared/build/reports/kover/report.xml
```

Resultado de la última medición (94 tests, 0 fallos):

| Métrica | Cobertura |
|---------|-----------|
| Líneas | 84,3 % (954 de 1132) |
| Instrucciones | 85,2 % |
| Ramas | 64,4 % |
| Métodos | 76,2 % |

El dominio (`feature/slicer/domain`) y los componentes de UI quedan casi totalmente cubiertos. Lo
que baja el total es código que no se ejecuta en JVM: la cámara de Android, los módulos Koin y las
clases de recursos generadas. Esas partes se comprueban con las pruebas E2E y en dispositivo.

## Documentación del proyecto

- `steering/`: convenciones, reglas y stack técnico.
- `specs/slicer/`: requisitos, diseño y tareas de la feature.
- `pipeline/slicer.md`, `qa/slicer-report.md` y `reviews/slicer.md`: registro del proceso de
  generación, QA y revisión.
- `design/`: diseño de referencia y licencia de las fuentes.

El proyecto se generó con la cascada de agentes de Android Agentic Forge.

## Limitaciones conocidas

- La cobertura de ramas es del 64,4 %.
- iOS sin compilar ni verificar.
- Tema oscuro sin captura de verificación.

## Licencia

El proyecto se distribuye bajo la licencia MIT (`LICENSE`): puedes usarlo, copiarlo, modificarlo y
distribuirlo. Las fuentes se distribuyen bajo licencia SIL OFL (`design/OFL-fonts.txt`).
