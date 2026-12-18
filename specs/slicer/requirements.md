# Requisitos — slicer

> Fuente: `design/ar_camera.html` + decisiones confirmadas con el usuario.

## Introducción
Pantalla única de **Easy Slicer**: muestra la cámara en vivo y superpone una guía fija
(círculo, cuadrado u óvalo) con líneas de corte que dividen lo enfocado en N partes iguales.
La guía no analiza la imagen: es solo una referencia visual.

## Alcance
- **Dentro**: visor con cámara + overlay, selector de forma, stepper de porciones (2–16),
  atajos 4/6/8/12, rotación ±15°, reinicio, linterna, permiso de cámara, tema claro/oscuro.
- **Fuera**: captura de foto, detección de objetos, mover/escalar la guía con gestos,
  cámara real en iOS (stub), persistencia de preferencias.

## Decisiones confirmadas
| Tema | Decisión |
|------|----------|
| Plataforma | Android funcional; iOS = stub `expect/actual` (no verificable en Linux) |
| Título | Genérico "Easy Slicer"; el subtítulo se calcula |
| Tema | Claro/oscuro según sistema; fuentes empaquetadas (Outfit, Hanken Grotesk, JetBrains Mono) |
| Linterna | Real (torch de CameraX) |
| Overlay | Cuadrado 1:1, centrado, máximo 260dp |
| Permiso denegado | Pantalla con botón para abrir ajustes |
| Idiomas | `en` (base) y `es` |

## Criterios de aceptación

### Estado inicial y cabecera
- **AC-1** — Al abrir la app con permiso concedido se ve la cámara en vivo a pantalla del visor, con las
  cuatro esquinas de retícula y el overlay centrado, cuadrado y de hasta 260dp.
- **AC-2** — El estado inicial es forma Round, 8 porciones, rotación 0°. La cabecera muestra
  "Easy Slicer" y el subtítulo "Round · 45° per slice".
- **AC-3** — La píldora de estado muestra "Aligned · N slices" (o "Aligned · N squares" si la
  forma es Square).

### Número de porciones
- **AC-4** — "+" suma 1 y "−" resta 1 a N. N siempre está en [2, 16]; "−" se deshabilita en 2 y
  "+" en 16.
- **AC-5** — Los atajos 4, 6, 8 y 12 fijan N a ese valor; el atajo igual a N actual aparece resaltado.
- **AC-6** — El valor de N se muestra en el stepper y es un campo editable numérico; un valor
  fuera de rango o inválido se ajusta al límite más cercano (vacío/inválido → mínimo).

### Geometría de la guía
- **AC-7** — Round: círculo discontinuo con N radios desde el centro, separados 360/N grados; el
  primer radio apunta hacia arriba. Marca central visible.
- **AC-8** — Oval: igual que Round sobre una elipse (más ancha que alta); los radios terminan en
  la elipse.
- **AC-9b** — Triangle: triángulo equilátero discontinuo con N cortes desde el centro hasta puntos
  equiespaciados del perímetro (porciones de igual área); el primero apunta al vértice superior.
  Marca central visible.
- **AC-9** — Square: cuadrado discontinuo con cuadrícula de `cols = ceil(√N)` columnas y
  `rows = ceil(N / cols)` filas; se dibujan `cols−1` líneas verticales y `rows−1` horizontales.
  Sin marca central.
- **AC-10** — Subtítulo: Round/Oval → "<Forma> · <g>° per slice" donde g = 360/N sin decimales si
  360 es divisible por N y con un decimal si no. Triangle → "Triangle · N equal parts". Square → "Square · C×R grid".

### Interacción
- **AC-11** — Cambiar la forma conserva N y la rotación.
- **AC-12** — Rotar a la izquierda/derecha resta/suma 15° a toda la guía (incluida Square); la
  rotación se normaliza a [0, 360).
- **AC-13** — Reiniciar restaura Round, N=8 y rotación 0°.
- **AC-14** — La linterna alterna encendido/apagado y cambia su ícono. Si el dispositivo no tiene
  flash, el botón queda deshabilitado.

### Permisos
- **AC-15** — Sin permiso de cámara se solicita automáticamente al entrar. Mientras se espera, no se
  muestra el visor.
- **AC-16** — Si el usuario lo deniega se muestra una pantalla con explicación y botón
  "Reintentar" (si aún puede pedirse) o "Abrir ajustes" (si está denegado permanentemente).
- **AC-17** — Al volver de ajustes con el permiso concedido, la app muestra el visor.

### Presentación
- **AC-18** — Tema claro/oscuro según el sistema, con los colores del diseño y las fuentes
  Outfit / Hanken Grotesk / JetBrains Mono.
- **AC-19** — Todo texto visible y `contentDescription` salen de recursos en `en` y `es` con
  las mismas claves.
- **AC-20** — La app compila para iOS con un stub (sin cámara real): muestra un marcador de
  posición en el visor y el resto de la pantalla funciona. *(Declarado; no verificable en Linux.)*
