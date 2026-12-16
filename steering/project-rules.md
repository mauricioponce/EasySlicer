---
inclusion: always
---

# Reglas del Proyecto — Easy Slicer

> Reglas duras, siempre presentes. Cualquier agente que trabaje en este proyecto DEBE
> respetarlas. Generadas por el Arquitecto a partir del framework Android Agentic Forge,
> **adaptadas a KMP + Compose Multiplatform** (la adaptación vive solo en este proyecto; `forge/`
> no se modifica).

## Identidad del proyecto
- **Nombre**: Easy Slicer
- **Package base**: `com.easyslicer`
- **minSdk / targetSdk / compileSdk**: 24 / 36 / 36
- **Estructura**: `:shared` (KMP: dominio, presentación y UI compartida) + `:androidApp`
  (contenedor Android). Slicing vertical por feature, capas por paquete.
- **Plataformas**: Android funcional. iOS declarado con stub `expect/actual` (sin contenedor
  Xcode; no verificable desde Linux). El target JVM `desktop` existe **solo para ejecutar tests**.

## Principios innegociables
1. **Clean Architecture**: regla de dependencia hacia el dominio. El dominio es Kotlin puro
   (solo `commonMain`, sin Compose ni Android).
2. **Slicing vertical**: cada feature es autocontenida; nada de acoplamiento entre features.
3. **TDD**: test-first, red-green-refactor.
4. **MVI + UDF**: un `State` inmutable por pantalla, entrada única `onIntent`, Effects one-shot
   solo si hacen falta.
5. **DI por constructor** con Koin; el dominio no conoce el contenedor.
6. **Errores tipados**: `Outcome`/`AppError`; las excepciones de infraestructura no cruzan capas.
7. **Código de plataforma mínimo**: lo que no necesita APIs nativas vive en `commonMain`. Lo
   específico (cámara, permiso) se aísla tras `expect/actual` con interfaz pequeña.

## Orden de prioridad ante conflicto
`arquitectura > testing > código > proceso`

## Adaptaciones KMP respecto al forge Android
| Forge (Android) | Este proyecto (KMP/CMP) |
|-----------------|-------------------------|
| `app/` módulo único | `:shared` + `:androidApp` |
| `R.string` / `res/values` | Compose Resources: `shared/src/commonMain/composeResources/values*/strings.xml` + `stringResource(Res.string.x)` |
| Navigation Compose | No aplica: una sola pantalla |
| Koin Android | Koin multiplataforma (`koin-core`, `koin-compose`, `koin-compose-viewmodel`) |
| Compose UI Test instrumentado | Compose UI Test en `desktopTest` (JVM) |
| JUnit5 + MockK + Turbine | Igual, en `desktopTest` (el código común se ejecuta en la JVM) |

## Índice de skills aplicables
- **Arquitectura**: clean-architecture, vertical-slicing, module-structure, dependency-injection-koin
- **Testing**: tdd-workflow, unit-testing, flow-testing-turbine, coverage-policy, compose-ui-testing, e2e-maestro
- **Código**: kotlin-clean-code, coroutines-flow, mvi-presentation, compose-ui, error-handling, i18n-resources
- **Proceso**: git-pr-conventions, definition-of-done, code-review-checklist

## Referencias
- Stack técnico: #[[file:steering/tech-stack.md]]
- Convenciones: #[[file:steering/conventions.md]]
- Diseño de referencia: `design/ar_camera.html`

## Definition of Done
Cumple la skill `definition-of-done`. El PR Reviewer es el gate.

## Gobernanza
Solo el **Arquitecto** modifica estas reglas.
