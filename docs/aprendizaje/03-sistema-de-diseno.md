# 03 — Sistema de diseño: tokens, Material 3, Tailwind y contraste (tarea 0.1.6)

Antes de generar Angular definimos cómo se verá CareerPilot: tres propuestas, elección (Plaza + indicador de
Bitácora), maquetas de las pantallas de v1 y un documento de tokens aplicable tal cual al tema de Material y a
Tailwind. En esta sesión no se escribió código de la app. Rama: `docs/ui-design`.

## 1. Archivos nuevos o modificados y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `docs/design/DESIGN.md` | Fuente de verdad del diseño: colores con roles, tipografía, espaciado, radios, sombras, tema de Material, config de Tailwind, componentes base y reglas. |
| `docs/design/mockups/` (solo local) | Maquetas de las pantallas de v1 y de las tres direcciones comparadas. Son privadas: git las ignora. |
| `.gitignore` | Nueva regla `docs/design/mockups/` para que las maquetas nunca lleguen a GitHub. |
| `docs/adr/0007-direccion-visual-plaza.md` | Por qué Plaza y no las otras. |
| `docs/aprendizaje/03-sistema-de-diseno.md` | Este apunte. |
| `docs/ROADMAP.md` | Nueva tarea 0.1.6 (esta); las siguientes de v0.1 corren un número; registro de la sesión 5. |
| `docs/SETUP-WINDOWS.md`, `docs/adr/0005-…`, `docs/aprendizaje/02-…` | Solo se actualizaron números de tarea por el corrimiento. |

## 2. Flujo completo: de un token al píxel (y al modo oscuro)

Así viajará el color primario cuando exista el frontend (0.1.7):

1. **DESIGN.md** dice: el rol `primary` es `#6B3FA0` en claro y `#CDB4F5` en oscuro.
2. **`theme.scss`** (Sass) llama a `mat.theme(...)`. Al compilar, Material escribe en `<html>` la variable
   `--mat-sys-primary: light-dark(#6B3FA0, #CDB4F5);`. Todos sus componentes (botones, campos…) la usan.
3. **`tailwind.css`** declara `@theme inline { --color-primary: var(--mat-sys-primary); }`. Tailwind genera la
   utilidad `.bg-primary { background-color: var(--color-primary); }`.
4. En un componente escribimos `<a class="bg-primary text-on-primary rounded-full">`.
5. El **navegador** resuelve la cadena de variables y `light-dark()` elige el primer valor si
   `color-scheme` es `light` y el segundo si es `dark`.
6. La persona pulsa "modo oscuro": Angular añade la clase `theme-dark` a `<html>`, que pone
   `color-scheme: dark`. El navegador repinta con los valores oscuros: **sin tocar ni un componente**.

## 3. Conceptos

### Design tokens
Son decisiones de diseño con nombre: en vez de escribir `#6B3FA0` en 40 sitios, se escribe `primary`. Hay tres
niveles:
- **Referencia:** el valor crudo (`jacarandá = #6B3FA0`).
- **Sistema o rol:** para qué se usa (`primary` = color de la acción principal).
- **Componente:** dónde se aplica (`button.filled.container-color = primary`).

Cambiar la marca es cambiar un token, no buscar y reemplazar hex. *Curso relacionado:* CSS — variables
personalizadas (custom properties).

### Roles de color de Material 3
M3 no habla de "morado" sino de **roles en pareja**: `primary` y `on-primary` (el texto que va encima),
`primary-container` y `on-primary-container`, `surface` y `on-surface`… La regla: lo que va sobre `X` usa
`on-X`. Así el contraste queda garantizado por diseño en claro y en oscuro.

### Theming de Angular Material 3
`mat.theme((color, typography, density))` es un *mixin* de Sass que genera todas las variables `--mat-sys-*`.
- `color`: paletas para `primary` y `tertiary`, y `theme-type: color-scheme` para generar claro y oscuro con
  `light-dark()`.
- `typography`: `plain-family` (texto) y `brand-family` (títulos).
- `$overrides` / `mat.theme-overrides`: fija roles concretos con nuestros hex exactos.
- `ng generate @angular/material:theme-color` crea paletas M3 a partir de un color de marca.

*Curso relacionado:* Angular Material — Theming.

### Tailwind v4: `@theme` y `@theme inline`
En v4 ya no hay `tailwind.config.js`: el tema se escribe en CSS. `@theme { --color-mango: #F2A03D; }` crea la
utilidad `bg-mango`. Con `inline`, la utilidad usa directamente la variable que referenciamos
(`var(--mat-sys-primary)`), que es lo que permite que Tailwind "lea" el tema de Material.

**Lección de documentación de esta sesión:** Tailwind v4 **no está pensado para usarse con Sass**. Por eso el
tema de Material (Sass) y Tailwind (CSS puro) van en dos archivos distintos. Lo dice la documentación oficial
de compatibilidad; un tutorial viejo te diría que pongas todo en `styles.scss`.

### `color-scheme` y `light-dark()`
- `color-scheme: light dark` le dice al navegador "esta página soporta ambos; usa la preferencia del sistema".
- `light-dark(A, B)` es una función de color de CSS: vale `A` en modo claro y `B` en oscuro.
- Forzar un modo: `color-scheme: dark` en `<html>` (con una clase).

### Contraste WCAG 2.2 (nivel AA)
El contraste compara la **luminancia relativa** (L, de 0 = negro a 1 = blanco) de dos colores:

```
contraste = (L_clara + 0,05) / (L_oscura + 0,05)        → va de 1:1 a 21:1
L = 0,2126·R + 0,7152·G + 0,0722·B   (R, G, B "linealizados" desde 0-255)
```

Mínimos AA: **4,5:1** texto normal · **3:1** texto grande (≥ 24 px, o ≥ 18,66 px en negrita) · **3:1** bordes
de campos e íconos. Ejemplo calculado en la sesión: mango `#F2A03D` sobre blanco da 2,2:1 → no sirve como
texto; con texto berenjena `#1E1530` encima da 8,2:1 → sí sirve como relleno.

Segunda regla: **el color no puede ser la única señal**. Por eso "cumples" (chip relleno con ✓) y "te falta"
(chip punteado con +) también se distinguen por forma, útil para personas daltónicas.

*Curso relacionado:* Accesibilidad web (WCAG).

### Diseño con un elemento memorable
Una interfaz profesional no decora todo: elige **un** protagonista (el indicador de match) y deja el resto
sobrio. También tiene un solo movimiento automático (el arco que crece), que respeta
`prefers-reduced-motion`.

## 4. Comandos

En esta sesión no se ejecutó código. Comandos de git para cerrar (🆕 = primera vez en el proyecto):
- [ ] `git switch -c docs/ui-design`: crear la rama. Los archivos nuevos o modificados sin commit "viajan" a la rama nueva.
- [ ] 🆕 `git status --short`: lo mismo que `git status`, pero una línea por archivo (`??` nuevo, `M` modificado).
- [ ] 🆕 `git add docs/design/`: preparar **una carpeta completa**, salvo lo que `.gitignore` excluya.
- [ ] 🆕 `git check-ignore -v <ruta>`: muestra qué regla de `.gitignore` está ignorando ese archivo.
- [ ] `git diff --staged --stat` y `git commit -m "..."`: se hacen 3 commits temáticos (ver comandos del cierre).
- [ ] `git push -u origin docs/ui-design` y `gh pr create`.
- [ ] 🆕 `gh pr view --web`: abre el PR en el navegador.

## 5. Mini reto (15-30 min): completar el contraste del modo oscuro ✅ (resuelto con Claude, rama `docs/dark-contrast`)

### Solución paso a paso
1. **Qué se compara:** cada color de texto contra el fondo donde se escribe. La fila `on-primary` es el texto
   (`#17121F`) que va encima de `primary` (`#CDB4F5`), ambos de la columna "Oscuro".
2. **Medir:** en WebAIM, el texto va en *Foreground* y el fondo en *Background*; se lee *Contrast Ratio*.
3. **Comparar con el mínimo:** 4,5:1 para texto, 3:1 para bordes.

| Fila | Texto (o borde) | Fondo | Resultado | Mínimo |
|---|---|---|---|---|
| `on-primary` | `#17121F` | `#CDB4F5` | 10:1 | 4,5 |
| `on-primary-container` | `#E7DAFB` | `#3A2F4A` | 9,4:1 | 4,5 |
| `on-tertiary` | `#1E1530` | `#F6B866` | 9,9:1 | 4,5 |
| `on-tertiary-container` | `#F1ECF7` | `#3A2E1C` | 11,4:1 | 4,5 |
| `on-surface` | `#F1ECF7` | `#17121F` | 15,8:1 | 4,5 |
| `on-surface-variant` | `#BFB4CF` | `#221A2E` | 8,5:1 | 4,5 |
| `outline` | `#8F84A3` | `#221A2E` | 4,8:1 | 3 |
| `error` | `#F2B8B5` | `#221A2E` | 9,8:1 | 4,5 |
| `on-error-container` | `#F9DEDC` | `#8C1D18` | 7,2:1 | 4,5 |
| `inverse-on-surface` | `#322A3F` | `#F1ECF7` | 11,7:1 | 4,5 |
| `inverse-primary` | `#6B3FA0` | `#F1ECF7` | 6,4:1 | 4,5 |

Todas pasan, así que no hubo que cambiar ningún color. Los valores se calcularon con un script que aplica la
fórmula de §3. El fondo oscuro más claro es en realidad `surface-container-high` (`#3A2F4A`), no la tarjeta:
ahí `on-surface-variant` da 6,3:1 y `outline` cerca de 3,6:1, y ambos siguen pasando.

### Enunciado original

Es un trozo real de esta tarea: en `docs/design/DESIGN.md` §2, la columna **"Contraste oscuro"** tiene celdas
`_(reto)_`. Complétalas y deja el documento listo para la 0.1.7.

Pistas:
- Herramienta gratuita: el *Contrast Checker* de WebAIM (`https://webaim.org/resources/contrastchecker/`).
  Pon el color del texto en *Foreground* y el fondo en *Background*.
- Cada fila `on-X` se mide contra su `X` en oscuro (por ejemplo `on-primary #17121F` sobre `primary #CDB4F5`).
- `on-surface-variant` y `outline` se miden contra el fondo **más claro** donde aparecen en oscuro
  (`surface-container-low #221A2E`): es el peor caso.
- Escribe el resultado con una cifra decimal y coma, como el resto de la tabla (`10:1`, `7,4:1`).
- Si alguna fila **no** llega al mínimo (4,5:1 texto, 3:1 bordes), aclara el color de texto en pasos pequeños
  hasta que pase y actualiza también ese valor en §5 (`$overrides`).
- Bonus: calcula a mano uno de los pares con la fórmula de arriba y compáralo con WebAIM.
- Commit sugerido: `docs(design): add dark mode contrast ratios`.

## 6. Preguntas de entrevista

**1. ¿Qué son los design tokens y qué problema resuelven?**
> Son decisiones de diseño con nombre (color, tipografía, espaciado, radios) que se consumen en vez de valores
> sueltos. Separan el *qué* (rol: `primary`) del *cuánto* (`#6B3FA0`). Así un cambio de marca o el modo oscuro se
> hace cambiando tokens en un único lugar, y diseño y código comparten vocabulario. En CareerPilot los tokens
> viven como variables CSS de Material (`--mat-sys-*`) y Tailwind las reutiliza.

**2. ¿Cómo personalizas el tema de Angular Material 3 y cómo soportas modo oscuro?**
> Con el mixin `mat.theme()` en un archivo Sass global, pasando paletas (generadas con el schematic
> `theme-color`), tipografía y densidad; los valores exactos se fijan con `$overrides` o `mat.theme-overrides`.
> El mixin emite variables CSS con `light-dark()`, así que el modo depende de `color-scheme`: `light dark` sigue
> al sistema, y una clase en `<html>` puede forzarlo. Los componentes no se tocan: se personalizan con sus
> tokens, no sobrescribiendo su CSS interno.

**3. ¿Qué es el contraste AA y cómo garantizas accesibilidad más allá del color?**
> Es la relación de luminancia entre texto y fondo según WCAG: al menos 4,5:1 para texto normal y 3:1 para texto
> grande y componentes de interfaz. Se verifica en claro y en oscuro. Además, la información no debe depender
> solo del color (usar íconos o formas), el foco debe ser visible y todo debe poder usarse con teclado y tener
> etiquetas para lectores de pantalla.
