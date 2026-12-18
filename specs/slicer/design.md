# Diseño — slicer

## Arquitectura
Clean Architecture + MVI, slicing vertical, un único módulo KMP `:shared` y un contenedor
Android `:androidApp`. Sin capa `data`: no hay persistencia ni red.

```
feature/slicer/
├── domain/        # GuideShape, SlicerConfig, GuideGeometry, GuideSummary + use cases (Kotlin puro)
├── presentation/  # SlicerState/Intent/Effect/ViewModel, SlicerScreen, GuideOverlay,
│                  # components/ (dock, header, viewfinder), camera/ (expect/actual)
└── di/            # slicerModule
```

## Dominio
```kotlin
enum class GuideShape { Round, Triangle, Oval, Square }

data class SlicerConfig(
    val shape: GuideShape = Round,
    val slices: Int = 8,            // [MIN_SLICES, MAX_SLICES]
    val rotationDegrees: Int = 0,   // [0, 360)
) { companion object { MIN_SLICES = 2; MAX_SLICES = 16; DEFAULT_SLICES = 8; ROTATION_STEP = 15 } }
```
Use cases (una operación pública cada uno, `operator fun invoke`):
| Use case | Contrato |
|----------|----------|
| `ClampSlices(value: Int?)` | Ajusta a [2,16]; `null` → 2 |
| `RotateGuide(config, delta)` | Suma delta y normaliza a [0,360) |
| `BuildGuideGeometry(shape, slices)` | `GuideGeometry` normalizada al cuadrado unidad |
| `DescribeGuide(shape, slices)` | `GuideSummary` (datos, no texto) |

### Geometría normalizada (cuadrado unidad, derivada del viewBox 260 del HTML)
- Centro (0.5, 0.5). Round: radio 104/260 = 0.4. Oval: rx 112/260, ry 78/260.
  Triangle: equilátero con centroide en el centro, radio circunscrito 120/260.
  Square: lado 192/260, esquinas redondeadas 8/260.
- `GuideGeometry(outline: Outline, cuts: List<Segment>, showCenterMark: Boolean)`;
  `Outline` = `Circle | Ellipse | Triangle | RoundedSquare`.
- Radial: `angle_i = i·2π/N − π/2`; extremo = centro + (rx·cos, ry·sin).
- Triangle: N cortes del centro a puntos equiespaciados sobre el perímetro (porciones de igual
  área); el primero va al vértice superior, en sentido horario.
- Cuadrícula: `cols = menor c tal que c·c ≥ N` (aritmética entera), `rows = ceil(N/cols)`.

### Resumen (`GuideSummary`)
`Radial(shape, degreesPerSlice: Double)` | `Equal(shape, slices)` | `Grid(cols, rows)`. La presentación lo convierte a texto.

## Presentación (MVI)
```kotlin
data class SlicerState(
    val config: SlicerConfig = SlicerConfig(),
    val geometry: GuideGeometry,         // derivada de config
    val summary: GuideSummary,           // derivada de config
    val torchOn: Boolean = false,
    val torchAvailable: Boolean = false,
    val canDecrease: Boolean, val canIncrease: Boolean,
)
sealed interface SlicerIntent {
    data class SelectShape(val shape: GuideShape)
    data class SetSlices(val value: Int?)      // stepper, atajos y campo numérico
    data object Increment; data object Decrement
    data class Rotate(val delta: Int)          // ±15
    data object Reset
    data object ToggleTorch
    data class TorchAvailabilityChanged(val available: Boolean)
}
sealed interface SlicerEffect   // sin efectos one-shot por ahora (reservado)
```
`SlicerViewModel` es un reducer determinista que delega en los use cases. El permiso de cámara
es un estado de plataforma: lo gestiona la UI (`CameraPermissionGate`), no el ViewModel.

## UI
- `SlicerRoute` (koin viewModel + `CameraPermissionGate`) → `SlicerScreen(state, onIntent)` stateless.
- `Viewfinder`: `CameraPreview` (expect/actual) + `GuideOverlay` (`Canvas`) + retícula + píldora +
  botones de rotación/reinicio.
- `Dock`: chips de forma, `SliceStepper`, `QuickCounts`.
- `GuideOverlay` dibuja, por cada trazo, un halo blanco (5, 0.9 alfa) y encima el trazo del diseño
  (borde `ink` 2 discontinuo 10/6; cortes color `primary` 2.5). Las unidades escalan con `size/260`.
- La rotación se aplica con `rotate(degrees, pivot=centro)` sobre todo el dibujo.

## Plataforma (expect/actual)
```kotlin
@Composable expect fun CameraPreview(modifier: Modifier, torchEnabled: Boolean, onTorchAvailable: (Boolean) -> Unit)
@Composable expect fun rememberCameraPermissionState(): CameraPermissionState
```
- **Android**: CameraX (`ProcessCameraProvider` + `Preview` + `CameraXViewfinder`), torch con
  `cameraControl.enableTorch`; permisos con `ActivityResultContracts.RequestPermission`,
  rationale para distinguir denegación permanente; ajustes con `ACTION_APPLICATION_DETAILS_SETTINGS`.
- **iOS / desktop (stub)**: permiso siempre `Granted`, preview = marcador de posición, torch no disponible.

## Errores
No hay operaciones fallibles de dominio. El fallo de cámara se muestra en el visor como
marcador (sin crash) y la linterna queda deshabilitada.

## Estrategia de pruebas
| Capa | Herramienta | Qué |
|------|-------------|-----|
| Dominio | JUnit5 | geometría, clamp, rotación, resumen |
| Presentación | JUnit5 + Turbine | reducer por intent |
| UI | Compose UI Test (desktopTest) | dock, stepper, permisos, estados |
| E2E | Maestro | flujo de usuario en Android |
