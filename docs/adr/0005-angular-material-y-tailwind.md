# ADR-0005: Angular Material para componentes y Tailwind para layout

- **Estado:** Aceptado
- **Fecha:** 2026-11-29

## Contexto
El frontend necesita componentes complejos y accesibles (diálogos, datepicker, tablas, snackbar, drag & drop del
Kanban) y, a la vez, un diseño propio y responsive sin escribir CSS a mano para cada pantalla. El autor está
aprendiendo Angular desde cero y dedica ~10 h/semana: no hay tiempo para construir un sistema de componentes.
Presupuesto cero: ambas librerías son gratuitas y de código abierto.

## Decisión
Usar **Angular Material** (con el CDK) para los componentes interactivos y **Tailwind CSS** para el layout, el
espaciado, los colores de marca y los detalles de maquetación. Cada una hace lo que mejor sabe hacer: Material
no se usa para maquetar y Tailwind no se usa para reconstruir componentes que Material ya ofrece.

## Alternativas consideradas
- **Solo Angular Material:** los componentes son excelentes, pero el layout y los ajustes finos obligan a
  escribir mucho CSS propio, y el resultado se parece a cualquier otra app con Material.
- **Solo Tailwind:** máxima libertad visual, pero habría que construir a mano diálogos, datepicker y
  accesibilidad (foco, teclado, ARIA). Es mucho trabajo y fácil de hacer mal.
- **Otras librerías de componentes (PrimeNG, etc.):** válidas, pero Material es la opción oficial del equipo
  de Angular y la que más documentación tiene para aprender.

## Consecuencias
- ✅ Componentes accesibles listos para usar y maquetación rápida con clases utilitarias.
- ✅ Habilidades muy demandadas en ofertas de trabajo de Angular.
- ⚠️ Pueden chocar estilos: el reseteo base de Tailwind (*preflight*) cambia estilos de elementos HTML que
  Material también toca. Hay que revisar la integración al instalarlas (tarea 0.1.6) y probar botones,
  inputs y tipografía.
- ⚠️ Regla de uso para evitar un caos de estilos: no mezclar clases de Tailwind para "re-estilar" por dentro
  un componente de Material; para personalizarlo, usar sus *design tokens* o variables de tema.
- ⚠️ Dos sistemas de estilos que mantener y aumentan el tamaño del bundle; se vigilará con `npm run build`.
