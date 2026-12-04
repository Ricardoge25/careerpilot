# DESIGN — Sistema de diseño de CareerPilot

Dirección visual **Plaza** (colores y tipografía) con el **indicador de match semicircular** de la propuesta
Bitácora. Decisión: [ADR-0007](../adr/0007-direccion-visual-plaza.md). Conceptos explicados en el apunte
[03 — Sistema de diseño](../aprendizaje/03-sistema-de-diseno.md).

> Este documento es la fuente de verdad del diseño. El frontend (tarea 0.1.7 en adelante) lo implementa tal
> cual: si algo de la UI no cuadra con este documento, se corrige el código o se actualiza el documento en
> el mismo PR.

## 0. Maquetas

Las maquetas son **privadas**: no se suben a GitHub (`docs/design/mockups/` está en `.gitignore`). Existen solo
en el equipo del autor, como HTML estático que se abre con doble clic (no son código de la app). Git no las
respalda.

| Pantalla | Archivo | Tarea del ROADMAP |
|---|---|---|
| Iniciar sesión / crear cuenta | `mockups/login.html` | 0.2.7 |
| Tablero Kanban (5 columnas) | `mockups/tablero.html` | 0.3.4 |
| Guardar en el tablero (prellenado por la IA) | `mockups/dialogo-desde-analisis.html` | 0.5.8 |
| Nueva postulación a mano | `mockups/dialogo-manual.html` | 0.3.5 |
| Subir CV (vacío, subiendo, listo, error) | `mockups/cv.html` | 0.4.6 |
| Analizar vacante, modo claro | `mockups/analisis.html` | 0.5.8 |
| Analizar vacante, modo oscuro | `mockups/analisis-oscuro.html` | 0.5.8 |
| Tablero cargando con el aviso "despertando servidor" | `mockups/estados.html` | 0.1.11 |
| Referencia de estados: cargando, error y aviso breve (no es una pantalla) | `mockups/referencia-estados.html` | 1.2 |
| Móvil (tablero, análisis, login oscuro) | `mockups/movil.html` | todas |
| Exploración: las 3 direcciones descartadas o mezcladas | `mockups/exploracion/` | — |

También existen como artifacts privados del autor en claude.ai (canvas *CareerPilot — pantallas v1 (Plaza)* y
*CareerPilot — 3 direcciones visuales*), donde se comentaron las pantallas.

## 1. Personalidad y principios

**Plaza: cálida, optimista y cercana.** Buscar empleo cansa; la interfaz acompaña y celebra cada avance.
Colores de ciudad latinoamericana: jacarandá (morado) y mango (naranja).

1. **Una cosa importante por pantalla.** En el análisis, el indicador de match; en el tablero, las columnas.
2. **El mango significa "match".** Se reserva para el puntaje (chip "Match 78", punto del indicador) y para la
   acción principal flotante en móvil. No se usa como decoración.
3. **"Te falta" no es un error.** Se muestra con borde punteado y signo `+`, nunca en rojo: es algo por
   aprender, no un fracaso.
4. **Para cualquier profesión.** Textos y ejemplos de marketing (login, estados vacíos) no asumen que la
   persona es programadora. Los datos de ejemplo de las maquetas son solo de muestra.
5. **Tuteo y español neutro** para LATAM. Verbos claros: el botón dice lo que hace ("Guardar en el tablero",
   no "Enviar") y el aviso usa la misma palabra.
6. **Radios generosos, sin decoración gratuita:** nada de degradados ni bordes laterales de color en tarjetas.

## 2. Color

Los colores se definen **una sola vez** como tokens de sistema de Angular Material 3 (`--mat-sys-*`).
Tailwind los lee (§6). Cada token tiene valor claro y oscuro; el navegador elige con `light-dark()` según
`color-scheme` (§7).

| Token M3 (`--mat-sys-…`) | Nombre | Claro | Oscuro | Uso | Contraste claro | Contraste oscuro |
|---|---|---|---|---|---|---|
| `primary` | Jacarandá | `#6B3FA0` | `#CDB4F5` | Botón principal, arco del indicador, enlaces, foco de campos | 7,0:1 sobre `surface` | 10:1 sobre `surface` |
| `on-primary` | — | `#FFFFFF` | `#17121F` | Texto sobre `primary` | 7,4:1 | 10:1 |
| `primary-container` | Lila claro | `#EDE4FA` | `#3A2F4A` | Navegación activa, chips "cumples", pista del indicador | — | — |
| `on-primary-container` | — | `#4A2A75` | `#E7DAFB` | Texto sobre `primary-container` | 9,1:1 | 9,4:1 |
| `tertiary` | Mango | `#F2A03D` | `#F6B866` | Chip de match, punto del indicador, botón flotante móvil. **Solo relleno** | — | — |
| `on-tertiary` | — | `#1E1530` | `#1E1530` | Texto sobre mango | 8,2:1 | 9,9:1 |
| `tertiary-container` | Mango suave | `#FEF3E2` | `#3A2E1C` | Bloque "Qué destacar", aviso "despertando servidor" | — | — |
| `on-tertiary-container` | — | `#1E1530` | `#F1ECF7` | Texto sobre `tertiary-container` | 15:1 | 11,4:1 |
| `surface` / `background` | Fondo | `#F7F5FB` | `#17121F` | Fondo de la app | — | — |
| `on-surface` | Berenjena | `#1E1530` | `#F1ECF7` | Texto principal | 16:1 | 15,8:1 |
| `on-surface-variant` | Ciruela gris | `#5B5368` | `#BFB4CF` | Texto secundario, metadatos, etiquetas de campos | 6,7:1 sobre `surface` | 8,5:1 sobre tarjeta |
| `surface-container-low` | Tarjeta | `#FFFFFF` | `#221A2E` | Tarjetas, paneles, barra lateral, diálogos | — | — |
| `surface-container` | Columna | `#F0EBF7` | `#2D2439` | Columnas del Kanban, chips neutros | — | — |
| `surface-container-high` | — | `#E9E4F1` | `#3A2F4A` | Fondos de bloques destacados neutros | — | — |
| `outline` | Borde de campo | `#8A7F9C` | `#8F84A3` | Borde de campos y botones secundarios (≥ 3:1) | 3,7:1 sobre blanco | 4,8:1 sobre tarjeta |
| `outline-variant` | Divisor | `#E3DDEE` | `#3A2F4A` | Divisores y bordes decorativos | — | — |
| `error` | Rojo | `#B3261E` | `#F2B8B5` | Texto y borde de error en campos | 6,6:1 sobre blanco | 9,8:1 sobre tarjeta |
| `on-error` | — | `#FFFFFF` | `#601410` | Texto sobre `error` | — | — |
| `error-container` | Rojo suave | `#FCEEEE` | `#8C1D18` | Fondo de tarjetas de error | — | — |
| `on-error-container` | — | `#8C1D18` | `#F9DEDC` | Texto sobre `error-container` | 8,1:1 | 7,2:1 |
| `inverse-surface` | Snackbar | `#322A3F` | `#F1ECF7` | Fondo del aviso breve | — | — |
| `inverse-on-surface` | — | `#F1ECF7` | `#322A3F` | Texto del aviso breve | 11,7:1 | 11,7:1 |
| `inverse-primary` | — | `#F6B866` | `#6B3FA0` | Acción del aviso breve ("Reintentar") | 7,8:1 | 6,4:1 |

Los pares del modo oscuro pasan todos AA. Mínimos WCAG 2.2 AA: **4,5:1** para texto normal,
**3:1** para texto grande (≥ 24 px, o ≥ 18,66 px en negrita) y para bordes de controles e íconos.

Reglas de color:
- El mango **nunca** es color de texto sobre fondo claro (2,2:1: no pasa).
- Lo que deba distinguirse (cumples / te falta) se distingue también por **forma**: chip relleno con `✓`
  frente a chip punteado con `+`.
- No se usan colores fuera de esta tabla. Si hace falta uno nuevo, primero se añade aquí.

## 3. Tipografía

Dos familias de Google Fonts (gratuitas, licencia OFL):
- **Bricolage Grotesque** (`brand`): títulos y cifras. Tiene carácter, pero se lee bien.
- **Figtree** (`plain`): texto, etiquetas y botones. Redonda y legible en tamaños pequeños.

```html
<!-- frontend/src/index.html, dentro de <head> -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,600..800&family=Figtree:wght@400..700&display=swap" rel="stylesheet">
```

| Rol M3 | Familia | Tamaño / interlineado | Peso | Tracking | Dónde |
|---|---|---|---|---|---|
| `display-large` | Bricolage | 56 / 1,0 | 800 | −0,03 em | Titular del login |
| `headline-large` | Bricolage | 40 / 1,05 | 800 | −0,02 em | Título de pantalla ("Tus postulaciones") |
| `headline-small` | Bricolage | 28 / 1,15 | 800 | −0,02 em | Título de diálogo |
| `title-large` | Bricolage | 22 / 1,2 | 700 | 0 | Título de sección o resultado |
| `title-medium` | Bricolage | 16–18 / 1,2 | 700 | 0 | Cargo en la tarjeta, encabezado de columna |
| `body-large` | Figtree | 16 / 1,55 | 400 | 0 | Texto general, campos |
| `body-medium` | Figtree | 14 / 1,5 | 400 | 0 | Texto secundario, ayudas |
| `label-large` | Figtree | 14 | 600 | Material | Botones (valores de Material) |
| `label-medium` | Figtree | 13 | 600 | 0 | Chips, metadatos, contadores |
| Cifra del indicador | Bricolage | 60 / 1 | 800 | 0 | Número del match |

Reglas: sin mayúsculas sostenidas en etiquetas; líneas de texto de 80 caracteres como máximo; el tamaño
mínimo es 12 px y solo para notas al pie.

## 4. Espaciado, radios y elevación

**Espaciado:** base de 4 px, la escala por defecto de Tailwind (`--spacing: 0.25rem`). Valores habituales:
`2` (8 px) entre chips, `3`–`4` (12–16 px) dentro de tarjetas, `6` (24 px) entre bloques, `9` (36 px) de margen
lateral en escritorio y `5` (20 px) en móvil.

**Radios** (coinciden con los tokens de forma de M3 salvo `panel`):

| Token propio | Valor | Token M3 equivalente | Uso |
|---|---|---|---|
| `field` | 12 px | `--mat-sys-corner-medium` | Campos de formulario |
| `card` | 16 px | `--mat-sys-corner-large` | Tarjetas del Kanban, bloques internos |
| `panel` | 24 px | — (propio) | Columnas, paneles de resultado, tarjetas de estado |
| `dialog` | 28 px | `--mat-sys-corner-extra-large` | Diálogos, marco del panel del login |
| `full` | 9999 px | `--mat-sys-corner-full` | Botones, chips, navegación activa, barras de progreso |

**Elevación:** sombras suaves teñidas de morado solo en modo claro; en oscuro se usan bordes `outline-variant`.

| Nivel | Claro | Uso |
|---|---|---|
| 0 | ninguna | Columnas, bloques internos |
| 1 | `0 1px 0 #E3DDEE, 0 4px 12px rgb(74 42 117 / 0.06)` | Tarjetas |
| 2 | `0 1px 0 #E3DDEE, 0 8px 24px rgb(74 42 117 / 0.08)` | Panel de resultado |
| 3 | `0 24px 60px rgb(30 21 48 / 0.3)` | Diálogos (sobre un velo `rgb(30 21 48 / 0.5)`) |

## 5. Tema de Angular Material 3

Verificado en la guía oficial de theming (material.angular.dev): `mat.theme()` genera las variables
`--mat-sys-*` con `light-dark()`, acepta un mapa de color con `primary`, `tertiary` y `theme-type`, y los
valores se pueden reemplazar con su parámetro `$overrides` o con `mat.theme-overrides()`.

Pasos en la tarea 0.1.7:
1. Generar las paletas a partir de los colores de marca (desde `frontend/`). El schematic crea
   `src/styles/_theme-colors.scss` con `$primary-palette` y `$tertiary-palette`:
   `npx ng generate @angular/material:theme-color --primary-color "#6B3FA0" --tertiary-color "#F2A03D" --directory "src/styles/" --include-high-contrast false --is-scss true`
2. Escribir el tema. Las paletas generadas dan todos los tonos; los `$overrides` fijan los roles exactos de
   la tabla §2, para que la marca no dependa del algoritmo de tonos:

```scss
// frontend/src/styles/theme.scss  (Sass: solo Material, nada de Tailwind aquí)
@use '@angular/material' as mat;
@use './theme-colors' as cp; // archivo generado por el schematic theme-color

html {
  color-scheme: light dark; // por defecto sigue al sistema operativo (§7)

  @include mat.theme((
    color: (
      primary: cp.$primary-palette,
      tertiary: cp.$tertiary-palette,
      theme-type: color-scheme,
    ),
    typography: (
      plain-family: 'Figtree',
      brand-family: 'Bricolage Grotesque',
      bold-weight: 700,
      medium-weight: 600,
      regular-weight: 400,
    ),
    density: 0,
  ), $overrides: (
    primary: light-dark(#6B3FA0, #CDB4F5),
    on-primary: light-dark(#FFFFFF, #17121F),
    primary-container: light-dark(#EDE4FA, #3A2F4A),
    on-primary-container: light-dark(#4A2A75, #E7DAFB),
    tertiary: light-dark(#F2A03D, #F6B866),
    on-tertiary: light-dark(#1E1530, #1E1530),
    tertiary-container: light-dark(#FEF3E2, #3A2E1C),
    on-tertiary-container: light-dark(#1E1530, #F1ECF7),
    background: light-dark(#F7F5FB, #17121F),
    surface: light-dark(#F7F5FB, #17121F),
    on-surface: light-dark(#1E1530, #F1ECF7),
    on-surface-variant: light-dark(#5B5368, #BFB4CF),
    surface-container-low: light-dark(#FFFFFF, #221A2E),
    surface-container: light-dark(#F0EBF7, #2D2439),
    surface-container-high: light-dark(#E9E4F1, #3A2F4A),
    outline: light-dark(#8A7F9C, #8F84A3),
    outline-variant: light-dark(#E3DDEE, #3A2F4A),
    error: light-dark(#B3261E, #F2B8B5),
    on-error: light-dark(#FFFFFF, #601410),
    error-container: light-dark(#FCEEEE, #8C1D18),
    on-error-container: light-dark(#8C1D18, #F9DEDC),
    inverse-surface: light-dark(#322A3F, #F1ECF7),
    inverse-on-surface: light-dark(#F1ECF7, #322A3F),
    inverse-primary: light-dark(#F6B866, #6B3FA0),
  ));
}

html.theme-dark { color-scheme: dark; }
html.theme-light { color-scheme: light; }
```

> **Verificado en la 0.1.7:** `$overrides` acepta valores `light-dark(...)`. `brand-family` se aplica a
> `headline-large`, pero no a `title-medium`, `label-large` ni `body-large` (usan `plain-family`). Donde la
> tabla §3 pide Bricolage en `title-medium` se usa la clase `font-display`.

Personalizar un componente de Material: **solo** con sus tokens (mixins `mat.<componente>-overrides`, según la
documentación de cada componente), nunca con clases de Tailwind por dentro (regla del ADR-0005).

Componentes de Material que usa cada pantalla:

| Necesidad | Componente |
|---|---|
| Botones | `matButton` (relleno, con borde, de texto), `matIconButton`, `matFab` extendido (móvil) |
| Campos | `mat-form-field` con `appearance="outline"`, `matInput`, `mat-select`, `mat-datepicker` |
| Diálogo | `MatDialog` |
| Pestañas login / registro | `mat-button-toggle-group` |
| Chips | `mat-chip-set` (solo presentación) |
| Progreso | `mat-progress-bar` (subida de CV, cuota diaria) |
| Aviso breve | `MatSnackBar` |
| Kanban | CDK `DragDrop` (`cdkDropListGroup`, `cdkDropList`, `cdkDrag`) |

## 6. Tailwind CSS v4

Verificado en la documentación oficial (tailwindcss.com): la configuración va en CSS con `@theme`. Para que
una utilidad use otra variable CSS se usa `@theme inline`. Tailwind v4 **no está pensado para usarse con
Sass**, así que va en un archivo `.css` aparte del tema de Material.

```css
/* frontend/src/styles/tailwind.css  (CSS puro, sin Sass) */
@import "tailwindcss";

/* dark: solo para casos raros; los colores ya cambian solos con light-dark() */
@custom-variant dark (&:where(.theme-dark, .theme-dark *));

@theme inline {
  /* Colores: Tailwind lee los tokens de Material, no los duplica */
  --color-primary: var(--mat-sys-primary);
  --color-on-primary: var(--mat-sys-on-primary);
  --color-primary-container: var(--mat-sys-primary-container);
  --color-on-primary-container: var(--mat-sys-on-primary-container);
  --color-tertiary: var(--mat-sys-tertiary);
  --color-on-tertiary: var(--mat-sys-on-tertiary);
  --color-tertiary-container: var(--mat-sys-tertiary-container);
  --color-on-tertiary-container: var(--mat-sys-on-tertiary-container);
  --color-surface: var(--mat-sys-surface);
  --color-on-surface: var(--mat-sys-on-surface);
  --color-on-surface-variant: var(--mat-sys-on-surface-variant);
  --color-surface-container-low: var(--mat-sys-surface-container-low);
  --color-surface-container: var(--mat-sys-surface-container);
  --color-surface-container-high: var(--mat-sys-surface-container-high);
  --color-outline: var(--mat-sys-outline);
  --color-outline-variant: var(--mat-sys-outline-variant);
  --color-error: var(--mat-sys-error);
  --color-error-container: var(--mat-sys-error-container);
  --color-on-error-container: var(--mat-sys-on-error-container);

  /* Tipografía */
  --font-sans: "Figtree", ui-sans-serif, system-ui, sans-serif;
  --font-display: "Bricolage Grotesque", "Figtree", ui-sans-serif, sans-serif;

  /* Radios */
  --radius-field: var(--mat-sys-corner-medium);
  --radius-card: var(--mat-sys-corner-large);
  --radius-panel: 24px;
  --radius-dialog: var(--mat-sys-corner-extra-large);
}
```

Con esto existen utilidades como `bg-surface-container`, `text-on-surface-variant`, `font-display`,
`rounded-card` o `border-outline-variant`. Ejemplo de columna del Kanban:

```html
<section class="bg-surface-container rounded-panel p-3 flex flex-col gap-2.5">…</section>
```

Orden en `angular.json` → `styles`: primero `src/styles/theme.scss` y después `src/styles/tailwind.css`. El
reseteo de Tailwind (*preflight*) se revisa en la 0.1.7 contra botones e inputs de Material (riesgo anotado en
el ADR-0005).

## 7. Modo claro y oscuro

- Por defecto, `color-scheme: light dark`: la app sigue la preferencia del sistema operativo.
- Un botón de la barra superior permite forzar claro u oscuro: añade la clase `theme-light` o `theme-dark` a
  `<html>` y guarda la elección en `localStorage`.
- Como todos los colores salen de `light-dark()`, **no hay que escribir `dark:` en cada clase**. `dark:` se
  reserva para excepciones (por ejemplo, quitar sombras en oscuro: `shadow-sm dark:shadow-none`).
- En oscuro, las tarjetas no llevan sombra; se separan con borde `outline-variant`.
- Ojo: la variante `dark:` solo actúa con la clase `theme-dark`, no con el modo oscuro del sistema. El botón
  de tema (mini reto del apunte 04) debe poner siempre una de las dos clases.

## 8. Componentes base

### Botones
| Variante | Material | Estilo | Uso |
|---|---|---|---|
| Principal | `matButton="filled"` | Fondo `primary`, texto `on-primary`, radio `full`, `label-large` | Una sola acción principal por vista |
| Secundario | `matButton="outlined"` | Borde `outline` (o `primary` en "Probar la demo") | Cancelar, comprobar de nuevo |
| Texto | `matButton` | Solo texto `primary` | Acciones terciarias ("Analizar otra vacante") |
| Destructivo | `matButton` de texto | Texto `error` | "Eliminar", siempre con confirmación |
| Flotante (móvil) | `matFab` extendido | Fondo `tertiary` (mango), texto `on-tertiary`, radio 20 px | "Nueva" en el tablero móvil |

Área táctil mínima de **44 × 44 px**; Material añade su propio objetivo táctil de 48 px con densidad 0.

### Campos de formulario
`mat-form-field` con `appearance="outline"`: radio `field`, borde `outline`. Con foco, borde de 2 px
`primary` y etiqueta `primary`. Con error, borde y texto `error`, ícono de alerta y un mensaje que dice
**cómo** arreglarlo ("Escribe un enlace completo que empiece con https://"). Los obligatorios llevan `*` y una
nota "* Obligatorio" en el pie del formulario.

### Tarjeta de postulación (Kanban)
Fondo `surface-container-low`, radio `card`, elevación 1, padding 14 px. Contenido: empresa y ciudad
(`body-medium`, `on-surface-variant`), cargo (`title-medium`) y una fila de chips (match + fecha o modalidad).
Con foco de teclado: anillo de 3 px `tertiary` con 2 px de separación. En móvil, un botón de flecha
"Mover a otra columna" sustituye al arrastre.

### Columna del Kanban
Fondo `surface-container`, radio `panel`, padding 12 px. Encabezado en `title-medium` con un contador en
píldora (`surface-container-low`, texto `on-primary-container`).

### Chips de skills
| Tipo | Estilo | Contenido |
|---|---|---|
| Cumples | Relleno `primary-container`, texto `on-primary-container`, `label-medium` | `✓ Java` |
| Te falta | Borde punteado de 1,5 px `on-surface-variant`, sin relleno | `+ Docker` |
| Dato de la vacante | Relleno `surface-container` | `Remoto`, `Junior`, salario |

### Badge de match
Píldora `tertiary` (mango) con texto `on-tertiary` en peso 700: "Match 78". Si aún no se analizó: píldora
punteada "Sin analizar". Siempre con la palabra "Match": el número solo no se entiende.

### Indicador de match (el elemento memorable)
Solo aparece donde hay un resultado real (análisis). No se usa como decoración ni como ilustración.

- SVG `viewBox="0 0 240 150"`, arco de 180° con radio 96 centrado en (120, 124), trazo de 18 px con extremos
  redondeados.
- Pista: `primary-container`. Valor: `primary`, con `pathLength="100"` y `stroke-dasharray="<score> 100"`.
- Punto al final del arco: círculo de radio 11, relleno `tertiary` y borde de 4 px del color de la superficie.
  Posición: `x = 120 + 96·cos(π·(1 − s/100))`, `y = 124 − 96·sin(π·(1 − s/100))`.
- Número centrado: Bricolage 60/800, `on-surface`; debajo, "de 100" en `body-medium`, `on-surface-variant`.
- Accesibilidad: `role="img"` y `aria-label="Match 78 de 100"`.
- Frase al lado, según el puntaje: 0–49 "Match bajo", 50–74 "Match medio", 75–100 "Buen match". El color del
  arco **no** cambia por tramo: lo explica el texto.
- Movimiento: al mostrar un resultado, el arco crece de 0 al valor en 600 ms (`ease-out`). Es el **único**
  movimiento automático de la app; con `prefers-reduced-motion: reduce` se muestra directamente el valor.

### Estados
| Estado | Cómo se ve | Texto |
|---|---|---|
| Vacío | Borde punteado `outline-variant`, radio `card`, texto centrado `on-surface-variant` | Invita a actuar: "Nada por aquí. Si una postulación no avanza, arrástrala a esta columna…" |
| Cargando | Bloques `primary-container` con forma del contenido (*skeleton*), pulso suave salvo con movimiento reducido; `aria-busy="true"` | Sin texto |
| Error | Tarjeta `error-container`, borde `#F2B8B5`, título `title-large`, botón con borde `on-error-container`; `role="alert"` | Qué pasó y cómo arreglarlo, sin disculpas: "No pudimos conectar con el servidor. Revisa tu conexión…" |
| Aviso breve | `MatSnackBar`: `inverse-surface`, acción en `inverse-primary`, 6 s | "No se pudo mover la tarjeta. La devolvimos a Aplicada." + "Reintentar" |
| Despertando servidor | Banda `tertiary-container` arriba del contenido, mini arco animado, segundos transcurridos; `role="status"` | "Despertando el servidor… La versión gratuita se duerme tras 15 minutos sin uso. Puede tardar hasta un minuto." |

### Salud del servidor (no es una pantalla)
La persona usuaria no ve una página de estado: no le aporta nada. La app llama a `GET /api/health` al cargar y
solo muestra algo si hace falta: el aviso "despertando servidor" mientras Render arranca, o el estado de error
si no responde. La página "Servidor: OK" de la 0.1.8 es un paso técnico temporal del hito v0.1 y no entra en la
navegación. Un panel de administración queda fuera de v1.

## 9. Accesibilidad (obligatoria)

- Contraste AA de la tabla §2 en claro **y** en oscuro.
- Foco visible en todo lo interactivo: anillo de 3 px (`tertiary` sobre tarjetas, el anillo de Material en sus
  componentes). Nunca `outline: none` sin reemplazo.
- Todo se puede usar con teclado, incluido el Kanban (el CDK de Angular lo soporta: Tab, Espacio, flechas).
- HTML semántico: `<button>`, `<a href>`, `<label>` asociados a sus campos, `aria-label` en botones de solo
  ícono, `aria-current="page"` en la navegación.
- Íconos decorativos con `aria-hidden="true"`.
- Responsive móvil primero: barra lateral en escritorio (≥ 1024 px), barra inferior de 3 destinos en móvil (Tablero, Analizar, Mi CV); el
  Kanban muestra una columna a la vez bajo 768 px.

## 10. Reglas de uso

- ✅ Colores, radios y fuentes **solo** desde los tokens (`bg-primary`, `rounded-card`…). ❌ Nada de hex sueltos
  en componentes (`bg-[#6B3FA0]`).
- ✅ Tailwind para layout y espaciado. ❌ Tailwind para cambiar el interior de un componente de Material.
- ✅ Una acción principal (botón relleno) por vista. ❌ Dos botones morados juntos.
- ✅ Textos de la UI centralizados (para traducir después) y en tuteo. ❌ Mayúsculas sostenidas en etiquetas.
- ✅ El mango comunica "match". ❌ Mango como texto o como decoración.

## 11. Pendiente

- [ ] **Símbolo del logo:** hoy es un mini indicador semicircular; puede confundirse con el indicador de match.
  Decidir antes de la 1.4 (README) si se mantiene o se cambia.
- [x] Verificado en la 0.1.7 lo marcado en §5 (`light-dark()` en `$overrides`, roles de `brand-family`).
- [ ] Botón de tema claro/oscuro (§7): mini reto del apunte 04.
- [x] Mini reto del apunte 03: columna "Contraste oscuro" de §2 completada.
- [ ] Variante "Editar postulación": mismo diálogo que "Nueva postulación" con los datos cargados y el botón
  "Eliminar" (no tiene maqueta propia).
