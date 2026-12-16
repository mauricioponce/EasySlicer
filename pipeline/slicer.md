---
feature: slicer
created: 2026-12-15 18:20
updated: 2026-12-15 19:05
status: done
current_stage: done
package_base: com.easyslicer
---

# Pipeline — slicer (Easy Slicer)

## Objetivo
App KMP + Compose Multiplatform de una pantalla: cámara en vivo con una guía fija
(círculo, cuadrado u óvalo) que divide lo enfocado en N partes. Android funcional, iOS stub.
Diseño de referencia: `design/ar_camera.html`.

## Parámetros de inicialización
- `PACKAGE_BASE=com.easyslicer` · módulos `:shared` + `:androidApp` · minSdk 24 / target 36.
- Decisiones del usuario: forge sin modificar; Android primero; guías fijas; título genérico;
  tema claro/oscuro con fuentes empaquetadas; linterna real; overlay ≤260dp; permiso con ajustes.

## Progreso de la cascada

| Etapa | Agente | Estado | Artefacto | Notas |
|-------|--------|--------|-----------|-------|
| 1 | Arquitecto | done | `steering/*.md`, `gradle/libs.versions.toml`, `core/` | Versiones confirmadas por web; se mantiene el combo ya validado (ver tech-stack) |
| 2 | PO | done | `specs/slicer/` | AC-1..AC-20 |
| 3 | Dev (TDD) | done | `shared/src/**`, `androidApp/**` | 94 tests JVM |
| 4 | Pair Reviewer | done | `reviews/slicer.md` | Sin blockers; 3 observaciones menores |
| 5 | QA funcional | done | `qa/slicer-report.md`, `e2e/slicer/*.yaml` | Verificado en emulador API 37 |
| 6 | PR Reviewer | done | `reviews/slicer.md` | Aprobado con reservas documentadas |

## Loops registrados
| # | Origen | Destino | Motivo | Resuelto |
|---|--------|---------|--------|----------|
| 1 | QA | Dev | Crash al abrir en dispositivo: `MissingResourceException` de Compose Resources (faltaba `androidResources.enable = true` en `:shared`). Los tests JVM no lo detectaban. | Sí |

## Artefactos
- Spec (PO): `specs/slicer/{requirements,design,tasks}.md`
- Código/tests (Dev): `shared/`, `androidApp/`
- Reporte QA + E2E: `qa/slicer-report.md`, `e2e/slicer/`
- Veredicto PR: `reviews/slicer.md`

## Desviaciones del forge (documentadas, `forge/` intacto)
- Módulos `:shared` + `:androidApp` en vez de `app/` (AGP 8.13 exige app separada de la librería KMP).
- Los agentes del forge "razonan, no ejecutan": aquí un único ejecutor recorrió los roles y **sí**
  corrió Gradle, tests y la app en emulador.
- Tests escritos junto al código (no se registró una fase roja separada).

## Historial
- 18:20 — INIT: proyecto creado en `examples/easy-slicer`.
- 18:35 — ARCHITECT: build, catálogo de versiones, core, tema, steering.
- 18:45 — PO: Spec con AC-1..AC-20.
- 18:55 — DEV: dominio, MVI, UI, permisos, CameraX; 94 tests en verde; APK generado.
- 18:56 — QA → DEV: crash por recursos en Android; corregido y reverificado en emulador.
- 19:05 — PR_REVIEW: aprobado → DONE.
