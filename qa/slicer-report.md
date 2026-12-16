# Reporte QA — slicer

Entorno: emulador `Medium_Phone_API_37.0` (cámara virtual), APK debug, permiso concedido por `adb`.

| AC | Resultado | Evidencia |
|----|-----------|-----------|
| AC-1 | ✅ | Captura: cámara en vivo, retícula, overlay centrado |
| AC-2, AC-3 | ✅ | "Round · 45° per slice", "Aligned · 8 slices"; tests `SlicerScreenTest` |
| AC-4, AC-5, AC-6 | ✅ | Tests de UI/VM (límites 2 y 16, atajos, campo numérico) |
| AC-7, AC-8, AC-9 | ✅ | Tests de geometría; captura de Square 4×3 girado |
| AC-10 | ✅ | `SlicerFormatTest` (2..16) y UI ("51.4") |
| AC-11, AC-12, AC-13 | ✅ | Tests VM + verificación manual (rotación 30° visible) |
| AC-14 | ⚠️ Parcial | Lógica probada con tests; en el emulador no hay flash, así que el botón queda deshabilitado (comportamiento esperado). **Linterna física no verificada.** |
| AC-15..AC-17 | ✅ lógica / ⚠️ sistema | `CameraPermissionGateTest` cubre los 4 estados. El diálogo real y "Abrir ajustes" no se ejercitaron en el emulador (flow Maestro `camera-permission-denied.yaml` pendiente de correr). |
| AC-18 | ✅ claro / ⚠️ oscuro | Tema claro verificado en captura. Oscuro compila y se aplica por sistema, sin captura. |
| AC-19 | ✅ | Claves idénticas en `values/` y `values-es/` |
| AC-20 | ⚠️ No verificable | Stub iOS sin compilar: requiere macOS/Xcode |

## Defecto encontrado y corregido
- **Crash al abrir** (`MissingResourceException ... strings.commonMain.cvr`): faltaba
  `androidLibrary { androidResources { enable = true } }` en `shared/build.gradle.kts`.
  Causa: raíz de especificación de build, no de código. Corregido; app verificada tras el fix.

## Observaciones de diseño
- El botón de linterna usa un rayo (`flash_on/off`) y no el ícono de linterna del HTML.
- La altura mínima del visor es 240dp (el HTML pide 380) para no desbordar pantallas bajas.
