# 04 — El frontend: Angular 22 con el tema Plaza (tarea 0.1.7)

Generamos `frontend/` con el Angular CLI, conectamos Angular Material y Tailwind v4 al sistema de diseño y
dejamos una página de muestra temporal. Rama: `feat/frontend-setup`.

## 1. Archivos y por qué existen

| Archivo (en `frontend/`) | Para qué sirve |
|---|---|
| `package.json` / `package-lock.json` | Dependencias y scripts (`start`, `build`, `test`). El *lock* fija las versiones exactas. |
| `.nvmrc` | Dice a fnm que esta carpeta usa Node 24. |
| `angular.json` | Configuración del CLI: punto de entrada, estilos globales, límites de tamaño (*budgets*), tests. |
| `tsconfig*.json` | Configuración de TypeScript (`strict`), una para la app y otra para los tests. |
| `.postcssrc.json` | Activa el complemento de Tailwind durante el build. |
| `.editorconfig`, `.prettierrc`, `.vscode/` | Formato del código y ajustes del editor, generados por el CLI. |
| `src/index.html` | La única página HTML. Aquí van el idioma y las fuentes. |
| `src/main.ts` | Arranca la app: `bootstrapApplication(App, appConfig)`. |
| `src/app/app.config.ts` | Servicios globales (*providers*): router y manejo de errores. |
| `src/app/app.routes.ts` | Rutas. Todavía está vacío. |
| `src/app/app.ts` / `app.html` | Componente raíz: lógica y plantilla. Hoy muestra la página de muestra. |
| `src/app/app.spec.ts` | Tests del componente raíz. |
| `src/styles/_theme-colors.scss` | Paletas generadas a partir de los colores de marca. No se edita a mano. |
| `src/styles/theme.scss` | Tema de Angular Material (Sass). |
| `src/styles/tailwind.css` | Tailwind y la traducción de tokens de Material a clases. |

## 2. Flujo completo

Esta tarea todavía no llama al backend (eso es la 0.1.8). El recorrido de cargar la página es:

1. `npm start` ejecuta `ng serve`: compila TypeScript, Sass y Tailwind y sirve todo en el puerto 4200.
2. El navegador pide `index.html`, que contiene `<app-root>` vacío, y descarga el CSS, el JavaScript y las
   fuentes.
3. `main.ts` llama a `bootstrapApplication`, que crea el componente `App` dentro de `<app-root>`.
4. Angular pinta `app.html`. `@for` lee los signals `metSkills()` y `missingSkills()`.
5. El navegador resuelve los colores: la clase `bg-primary-container` usa `--mat-sys-primary-container`, que
   vale `light-dark(claro, oscuro)` y se elige según `color-scheme`.

Cadena de un color: **DESIGN.md → `$overrides` en `theme.scss` → variable `--mat-sys-*` → `@theme inline` en
`tailwind.css` → clase en el HTML**.

## 3. Conceptos

### Angular CLI
Herramienta de línea de comandos que crea, sirve, prueba y compila proyectos. Es parecido a Spring
Initializr más Maven. Usamos `npx`, que ejecuta un paquete sin instalarlo globalmente.
*Curso relacionado:* Angular — introducción y CLI.

### Componente standalone
Una clase con el decorador `@Component` que declara en `imports` todo lo que usa su plantilla. No necesita
módulos (`NgModule`).

```ts
@Component({
  selector: 'app-root',          // etiqueta HTML
  imports: [MatButtonModule],    // lo que usa la plantilla
  templateUrl: './app.html',
})
export class App {}
```

### Signals y zoneless
Un `signal()` es una caja con un valor que avisa cuando cambia. Se lee llamándolo (`metSkills()`) y se cambia
con `set` o `update`. Sin Zone.js, Angular usa esos avisos para saber qué repintar.

```ts
const count = signal(0);
count.set(5);
count.update((n) => n + 1); // función, como en la programación funcional de Java
console.log(count());       // 6
```

### Control flow `@for`
`@for (skill of metSkills(); track skill)` repite un bloque. `track` identifica cada elemento para no
repintar lo que no cambió.

### Material (Sass) y Tailwind (CSS) por separado
Material genera el tema con mixins de Sass. Tailwind v4 no está pensado para Sass, así que vive en un `.css`
aparte. Comparten las variables CSS: hay una sola fuente de verdad para el color.

### Qué verificamos del tema
- `$overrides` acepta `light-dark()`.
- El reseteo de Tailwind no deforma los botones de Material.
- `brand-family` (Bricolage) se aplica a `headline-large`, pero **no** a `title-medium`, `label-large` ni
  `body-large`, que usan Figtree. Para un título de tarjeta en Bricolage se usa la clase `font-display`.

### Tests con Vitest y `TestBed`
| Angular | Equivalente en Java |
|---|---|
| Vitest (`describe`, `it`, `expect`) | JUnit 5 y AssertJ |
| `TestBed` | El contexto de pruebas de Spring |
| `fixture.whenStable()` | Esperar a que termine el trabajo pendiente antes de comprobar |

## 4. Comandos usados

| Comando | Qué hace |
|---|---|
| `fnm use 24` | Cambia a Node 24 solo en esa terminal. Funciona en PowerShell, no en CMD sin configuración. |
| `npx @angular/cli@22 new ...` | Genera el proyecto. Ojo con los espacios entre argumentos. |
| `npm install <paquete>` | Añade una dependencia y actualiza `package.json` y el *lock*. |
| `npx ng generate @angular/material:theme-color ...` | Genera las paletas de color. |
| `npm start` | Servidor de desarrollo en `localhost:4200`, con recarga automática. |
| `npm test -- --watch=false` | Corre los tests una vez. Lo que va tras `--` se pasa a `ng test`. |
| `npm run build` | Build de producción en `dist/`. |
| `Remove-Item <ruta>` | Borra un archivo en PowerShell. |

Git:
- [ ] `git status --short`: lista los cambios (`D` borrado, `??` nuevo).
- [ ] `git add frontend docs`: prepara esas dos carpetas (respetando `.gitignore`).
- [ ] `git diff --staged --stat`: revisar que no entre `node_modules`.
- [ ] `git commit`, `git push -u origin feat/frontend-setup`, `gh pr create`.

## 5. Mini reto (15-30 min): botón de modo claro/oscuro

La app lo necesita (DESIGN.md §7). Añade a la página un botón que alterne entre claro y oscuro y recuerde la
elección al recargar.

Pistas:
- Un `signal<'light' | 'dark'>` para el tema actual.
- El valor inicial sale de `localStorage.getItem('theme')`; si no hay nada, de
  `window.matchMedia?.('(prefers-color-scheme: dark)').matches` (el `?.` evita que falle en los tests, donde
  `matchMedia` no existe).
- Para aplicarlo: `document.documentElement.classList.toggle('theme-dark', esOscuro)` y lo mismo con
  `theme-light`.
- El botón: `<button matButton type="button" (click)="toggleTheme()">`. El texto debe decir lo que hará
  ("Usar modo claro" / "Usar modo oscuro").
- Guarda con `localStorage.setItem('theme', ...)`.
- Bonus: un test que haga clic y compruebe la clase en `document.documentElement`.
- Commit sugerido: `feat(ui): add light and dark theme toggle`.

## 6. Preguntas de entrevista

**1. ¿Qué es un componente standalone en Angular?**
> Un componente que declara sus propias dependencias en `imports`, sin pertenecer a un `NgModule`. Es el
> estilo por defecto en las versiones actuales: reduce código repetitivo y facilita la carga diferida.

**2. ¿Qué es un signal y qué relación tiene con *zoneless*?**
> Un signal es un valor reactivo que notifica a quienes lo leen cuando cambia. Antes, Zone.js interceptaba
> eventos y temporizadores para adivinar cuándo revisar la vista. En una app zoneless Angular se entera por
> los signals (y los eventos de plantilla), con menos peso y repintados más predecibles.

**3. ¿Cómo implementarías modo claro y oscuro sin duplicar estilos?**
> Definiendo los colores como variables CSS con `light-dark(claro, oscuro)` y controlando `color-scheme` en
> `<html>`. Los componentes usan solo las variables, así que no necesitan reglas distintas por modo.
