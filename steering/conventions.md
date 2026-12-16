---
inclusion: always
---

# Convenciones — Easy Slicer

## Estructura de paquetes (bajo `com.easyslicer`)
```
shared/src/
├── commonMain/kotlin/com/easyslicer/
│   ├── EasySlicerRoot.kt          # raíz de UI compartida
│   ├── core/{di,ui/theme,common,dispatchers}/
│   └── feature/slicer/
│       ├── domain/                # GuideShape, SlicerConfig, geometría, use cases (Kotlin puro)
│       ├── presentation/          # State/Intent/ViewModel/Screen
│       │   ├── components/        # Composables reutilizables de la feature
│       │   └── camera/            # expect/actual: CameraPreview, permiso
│       └── di/                    # módulo Koin
├── commonMain/composeResources/   # values/ (en), values-es/, font/
├── androidMain/ · iosMain/ · desktopMain/   # actuals (iOS y desktop son stubs)
└── desktopTest/                   # tests JVM (JUnit5, Turbine, Compose UI Test)
androidApp/                        # Application + MainActivity + manifest
```
No hay capa `data`: la feature no persiste ni consume red. Si aparece, se añade `data/`.

## Naming (MUST)
- Paquetes de capa: `domain`, `presentation`, `di` (y `data` si aplica).
- Use cases: clase con una sola `operator fun invoke` (`ClampSlices`, `RotateGuide`).
- MVI: `SlicerState`, `SlicerIntent`, `SlicerViewModel`.
- Archivos de actual: `<Nombre>.android.kt`, `.ios.kt`, `.desktop.kt`.
- Tags de test: constantes `TAG_*` públicas junto al composable que los usa.

## Visibilidad
- `internal` para composables auxiliares y helpers de presentación.
- `public` para dominio, `SlicerRoute`/`SlicerScreen`, el tema, los módulos Koin y los
  contratos `expect`.

## i18n (MUST — skill `i18n-resources`, adaptada a Compose Resources)
- Todo texto visible y `contentDescription` en `values/strings.xml` (en) y `values-es/` (es)
  con las mismas claves, prefijo `slicer_`, placeholders posicionales (`%1$s`).
- El dominio devuelve datos (`GuideSummary`), nunca texto; la UI lo convierte a recursos.
- Los tests resuelven el texto con `getString(Res.string.x)`, no con literales.

## Tema
- Tokens de color y tipografía copiados de `design/ar_camera.html`. Overlay sobre la cámara usa
  colores fijos (`overlayDark`, `overlayAccent`, `overlayHalo`) independientes del tema.

## Commits y ramas
- Ramas `feature/<id>`; Conventional Commits con scope (`feat(slicer): ...`).
