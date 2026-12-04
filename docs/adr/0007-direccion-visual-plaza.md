# ADR-0007: Dirección visual "Plaza" con indicador de match semicircular

- **Estado:** Aceptado
- **Fecha:** 2026-12-03

## Contexto
Antes de generar el frontend (0.1.7) hacía falta fijar la identidad visual para no rehacer estilos después.
CareerPilot es para personas de cualquier profesión que buscan empleo en LATAM, y también es la pieza central
del portafolio del autor: tiene que verse profesional y propia, no como una plantilla de Material sin tocar.
Restricciones: Angular Material + Tailwind (ADR-0005), contraste AA, teclado, móvil primero, modo claro y
oscuro, fuentes gratuitas.

## Decisión
Usar la dirección **Plaza**: cálida y optimista, primario jacarandá `#6B3FA0`, acento mango `#F2A03D`
reservado para el match, tipografías Bricolage Grotesque (títulos) y Figtree (texto), radios generosos. De la
dirección Bitácora se toma el **indicador de match semicircular**, que solo aparece donde hay un resultado de
análisis. Los colores se definen una vez como tokens de Material 3 (`--mat-sys-*`) y Tailwind los lee con
`@theme inline`. Detalle completo en [docs/design/DESIGN.md](../design/DESIGN.md).

## Alternativas consideradas
- **Bitácora** (azul cabina + ámbar, Archivo en tres anchos, estética de instrumento): la más ligada al nombre
  CareerPilot, pero más fría para alguien estresado buscando empleo. Se conservó solo su indicador.
- **Claridad** (verde pino + arena, Schibsted Grotesk + Atkinson Hyperlegible): muy legible y tranquila, pero
  menos memorable para un portafolio.
- **Material 3 por defecto** (paleta predefinida, Roboto): cero trabajo de diseño, pero idéntica a miles de
  apps; justo lo que se quería evitar.

Las tres propuestas se compararon con maquetas privadas del autor, que no se publican en el repositorio.

## Consecuencias
- ✅ Identidad propia y reconocible; el indicador da una imagen clara para el README y la demo.
- ✅ Una sola fuente de verdad del color: cambiar un token en el tema de Material cambia también las clases de
  Tailwind, en claro y en oscuro.
- ✅ El color no es la única señal (formas ✓ / + en las skills), lo que ayuda a la accesibilidad.
- ⚠️ El mango no sirve como color de texto sobre fondos claros (2,2:1): queda limitado a rellenos.
- ⚠️ Dos fuentes web añaden peso a la carga inicial; se cargan solo los pesos usados y con `display=swap`.
- ⚠️ El símbolo del logo (un mini semicírculo) puede confundirse con el indicador; queda pendiente revisarlo
  antes de la tarea 1.4.
- ⚠️ Hay que verificar en la 0.1.7 que `$overrides` de `mat.theme` acepte `light-dark()`.
