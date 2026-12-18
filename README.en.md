# Easy Slicer

**English** | [Español](README.md)

Easy Slicer is a Kotlin Multiplatform app built with Compose Multiplatform that helps you divide a
base (cake, pizza, tray) into equal slices. It shows the live camera and overlays a dashed guide
that splits whatever you are focusing on into 2 to 16 parts.

Reference design: `design/ar_camera.html`.

## Features

- **Guide shape:** round, triangle, oval or square. Round and oval are split into radii from the center.
  Triangle (equilateral) is split into equal-area parts with cuts from the center.
  Square is split into a grid.
- **Number of slices:** 2 to 16, with −/+ buttons, a numeric field and quick picks 3, 5, 7 and 13.
  The value is always clamped to that range.
- **Rotation:** turn the guide in ±15° steps.
- **Line style:** three widths (thin by default, medium and thick) and three colors (dark by
  default, white and yellow) so the guide stands out from the background.
- **Reset:** restores shape, slices, rotation, width and color to their defaults.
- **Flashlight:** toggled from the header when the device has one.
- **On-screen info:** the subtitle shows the degrees per slice or the grid size, and a status pill
  shows the number of slices.
- **Light and dark theme**, with English and Spanish text.

## Platform status

| Platform | Status |
|----------|--------|
| Android | Working and tested on device (CameraX, flashlight, camera permission) |
| iOS | Declared, with an `expect/actual` stub. No Xcode container, not verified |
| Desktop (JVM) | Only used to run tests. Not a distributable app |

## Requirements

- JDK 21 (the project uses `jvmToolchain(21)`).
- Android SDK with `compileSdk` 36. The app supports Android 7.0 and up (`minSdk` 24).
- An Android device or emulator to run the app.
- Maestro, only if you want to run the E2E tests.

## Build and run

```bash
cp local.properties.sample local.properties   # set sdk.dir to your Android SDK
./gradlew :shared:desktopTest                 # unit and UI tests (JUnit 5, Turbine, Compose UI Test)
./gradlew :androidApp:assembleDebug           # APK in androidApp/build/outputs/apk/debug/
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

`local.properties` is not versioned.

### E2E tests

With an emulator or device connected:

```bash
maestro test e2e/slicer/
```

The flows are in `e2e/slicer/` (`slice-guide.yaml` and `camera-permission-denied.yaml`).

## Architecture

The project has two Gradle modules:

- `:shared`: Kotlin Multiplatform code with domain, presentation and shared UI.
- `:androidApp`: Android container (Activity, Application and manifest).

Inside `:shared`:

```
shared/src/
├── commonMain/     Domain, MVI, Compose UI, theme, DI and resources (strings, fonts)
├── androidMain/    Camera (CameraX), flashlight and camera permission
├── iosMain/        Camera and permission stub
├── desktopMain/    Camera stub to run the UI on the JVM
└── desktopTest/    Tests (JUnit 5, MockK, Turbine, Compose UI Test)
```

Feature code lives in `commonMain/kotlin/com/easyslicer/feature/slicer/`:

| Layer | Contents |
|-------|----------|
| `domain` | Pure logic with no UI dependencies: `SlicerConfig`, `BuildGuideGeometry`, `DescribeGuide`, `ClampSlices`, `RotateGuide` |
| `presentation` | `SlicerViewModel` (MVI with a deterministic reducer), `SlicerState`, `SlicerIntent` and `SlicerScreen` |
| `presentation/components` | `Viewfinder`, `GuideOverlay` and controls (shape, slices, width and color selectors) |
| `presentation/camera` | Camera preview and permission behind `expect/actual` |
| `di` | Feature Koin module |

Data flow: the screen emits a `SlicerIntent`, `SlicerViewModel` reduces it to a new `SlicerState`
(config, geometry and summary), and the UI renders it. Geometry is computed normalized and
unrotated. Rotation is applied when drawing.

## Stack

- Kotlin 2.4
- Compose Multiplatform 1.10 and Material 3
- Koin (dependency injection)
- CameraX (Android)
- Kotlin Coroutines
- Multiplatform Lifecycle ViewModel
- Gradle with Android Gradle Plugin 8.13
- Tests: JUnit 5, MockK, Turbine and Compose UI Test
- Coverage: Kover
- E2E: Maestro

Versions are in `gradle/libs.versions.toml`.

## Test coverage

Tests run on the JVM (`desktopTest`) and coverage is measured with Kover:

```bash
./gradlew :shared:koverHtmlReport   # shared/build/reports/kover/html/index.html
./gradlew :shared:koverXmlReport    # shared/build/reports/kover/report.xml
```

Result of the latest measurement (94 tests, 0 failures):

| Metric | Coverage |
|--------|----------|
| Lines | 84.3% (954 of 1132) |
| Instructions | 85.2% |
| Branches | 64.4% |
| Methods | 76.2% |

The domain (`feature/slicer/domain`) and the UI components are almost fully covered. The total is
pulled down by code that does not run on the JVM: the Android camera, the Koin modules and the
generated resource classes. Those parts are checked with the E2E tests and on a device.

## Project documentation

- `steering/`: conventions, rules and tech stack.
- `specs/slicer/`: requirements, design and tasks for the feature.
- `pipeline/slicer.md`, `qa/slicer-report.md` and `reviews/slicer.md`: record of the generation,
  QA and review process.
- `design/`: reference design and font license.

The project was generated with the Android Agentic Forge agent cascade.

## Known limitations

- Branch coverage is 64.4%.
- iOS is not compiled or verified.
- Dark theme has no verification screenshot.

## License

The project is released under the MIT license (`LICENSE`): you can use, copy, modify and
distribute it. The fonts are distributed under the SIL OFL license (`design/OFL-fonts.txt`).
