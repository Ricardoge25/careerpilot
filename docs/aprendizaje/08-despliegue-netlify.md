# 08 — El frontend en producción: Netlify y el aviso de arranque en frío (tarea 0.1.11)

Con esta tarea se cumple la meta de la semana 1: <https://careerpilot-latam.netlify.app> llama al backend en
Render y muestra **Servidor: OK**. Ramas: `feat/netlify-deploy` (código) y `docs/netlify-note` (este apunte).

## 1. Archivos y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `netlify.toml` (raíz) | Cómo construye y publica Netlify el frontend. |
| `frontend/src/environments/environment.ts` | `apiUrl` apunta a Render en el build de producción. |
| `frontend/src/app/app.ts` | Nuevo estado `'waking'`, método `checkServer()` y el temporizador. |
| `frontend/src/app/app.html` | Mensaje de "despertando" y botón **Comprobar de nuevo**. |
| `frontend/src/app/app.spec.ts` | Dos tests nuevos (aviso por lentitud y reintento). |

Variable de Render: `CORS_ALLOWED_ORIGINS=https://careerpilot-latam.netlify.app`.

## 2. Flujo completo de un request en producción

1. El navegador pide `careerpilot-latam.netlify.app`; Netlify entrega `index.html` y los archivos estáticos.
2. Angular arranca y `App` llama a `checkServer()`: estado `'checking'` y se programa un temporizador de 3 s.
3. `HealthService` envía `GET https://careerpilot-api-e842.onrender.com/api/health` con
   `Origin: https://careerpilot-latam.netlify.app`.
4. Si Render está dormido, la petición espera. A los 3 s el temporizador pasa el estado a `'waking'` y la
   página explica que el servidor está despertando.
5. Cuando arranca el contenedor, Spring comprueba el origen contra `CORS_ALLOWED_ORIGINS`, responde
   `{"status":"UP"}` con `access-control-allow-origin`, y el estado pasa a `'ok'`.
6. Si falla, el estado es `'error'` y aparece **Comprobar de nuevo**, que repite desde el paso 2.

Comprobado: el origen de Netlify recibe `200` con la cabecera CORS, y un origen desconocido recibe `403`.

## 3. Conceptos

### Build de producción y `environment.ts`
`ng build` usa por defecto la configuración de producción y deja `environment.ts` tal cual; `npm start` usa
la de desarrollo y lo reemplaza por `environment.development.ts` (`fileReplacements`). La URL de Render quedó
**incrustada en el JavaScript** del build: por eso un `apiUrl` nunca debe llevar secretos.

### Un `netlify.toml` en un monorepo
`base = "frontend"` dice dónde está el proyecto, `publish` es relativo a esa carpeta y `command` es lo que se
ejecuta. `ignore` es un comando: si termina con código `0`, Netlify **omite** el despliegue; así un cambio solo
en `docs/` o en el backend no gasta créditos.

**Ojo:** el comando `ignore` se ejecuta **dentro de la carpeta base** (`frontend/`). La primera versión usaba
rutas desde la raíz (`-- frontend/ netlify.toml`), que desde `frontend/` no existen: Git veía "sin cambios" y
Netlify omitía todos los builds. La versión correcta usa `-- . ../netlify.toml` (ver apunte 10).

### Redirección para una SPA
Angular maneja sus rutas en el navegador. Si alguien recarga `/tablero`, Netlify no tiene ese archivo; la regla
`/* → /index.html` con estado `200` entrega la app y Angular resuelve la ruta.

### CORS en producción
El mismo mecanismo de la 0.1.8, pero el origen permitido sale de una variable de entorno de Render, no del
código. Cambiarla redespliega el backend.

### Temporizadores en Angular
Un `setTimeout` guardado en un campo (`wakingTimer`) se **cancela con `clearTimeout`** cuando llega la
respuesta; si no, quedaría un aviso pendiente que cambiaría el estado tarde.

### Tests con tiempo falso
`vi.useFakeTimers()` reemplaza los temporizadores: `vi.advanceTimersByTime(3000)` "avanza" 3 s al instante.
Hay que restaurar el tiempo real en `afterEach`, o se contagian los demás tests. Con una app zoneless se llama
a `fixture.detectChanges()` a mano para repintar.

### Créditos de Netlify
El plan gratuito da 300 créditos al mes, con tope fijo y sin cobros. Un despliegue a producción cuesta 15, y
el ancho de banda, 20 por GB. De ahí el `ignore`.
*Examen Cloud Practitioner:* en AWS el equivalente sería **S3** (archivos) + **CloudFront** (CDN) para el
frontend; el modelo de pago por uso es el mismo principio.

## 4. Pendiente de medir

No medimos todavía el arranque en frío ni la memoria en Render. El umbral de 3 s para mostrar el aviso es una
estimación; conviene ajustarlo con la medida real (espera 20 minutos sin visitar la app y mide con
`curl.exe -s -w "`nTiempo: %{time_total} s`n" https://careerpilot-api-e842.onrender.com/api/health`).

## 5. Comandos usados

| Comando | Qué hace |
|---|---|
| `npm test -- --watch=false` | Tests del frontend (6 en total). |
| `npm run build` | Build de producción en `frontend/dist/careerpilot-web/browser`. |
| `curl.exe -i -H "Origin: <url>" <api>/api/health` | Prueba CORS desde fuera del navegador. |

Git:
- [x] Dos commits en la misma rama: uno para la interfaz (`frontend`) y otro para la configuración
  (`netlify.toml`).
- [ ] `git switch main`, `git pull`, `git switch -c docs/netlify-note`, y luego `git add docs`, commit, push y PR.

## 6. Mini reto (15-30 min): primer job de CI del frontend

Es un trozo de la 0.1.12: comprobar en cada PR que el frontend compila y pasa sus tests.

Pistas:
- En `.github/workflows/ci.yml` añade un job `frontend` con `actions/setup-node` (`node-version-file:
  frontend/.nvmrc`, `cache: npm`, `cache-dependency-path: frontend/package-lock.json`).
- Pasos: `npm ci`, `npm test -- --watch=false` y `npm run build`, con `working-directory: frontend`.
- Los tests de Angular necesitan un navegador o `jsdom`; revisa qué usa tu proyecto antes de ejecutar.
- Commit sugerido: `ci: build and test the frontend on pull requests`.

## 7. Preguntas de entrevista

**1. ¿Por qué una SPA necesita una regla de redirección en el hosting?**
> Porque las rutas existen solo en el navegador. Si se recarga una ruta interna, el servidor busca un archivo
> que no existe. Reenviar todo a `index.html` con estado 200 deja que el enrutador del cliente lo resuelva.

**2. ¿Qué es el arranque en frío y cómo lo gestionas en la interfaz?**
> Es la demora de la primera petición cuando la plataforma debe arrancar una instancia apagada. En la
> interfaz se detecta que la respuesta tarda más de lo normal, se explica qué pasa y se ofrece reintentar, en
> vez de dejar un indicador de carga indefinido.

**3. ¿Por qué no pones secretos en el `environment.ts` de un frontend?**
> Porque el código del frontend se descarga completo en el navegador: cualquiera puede leerlo. Solo debe
> contener configuración pública (como la URL de la API); los secretos viven en el backend.
