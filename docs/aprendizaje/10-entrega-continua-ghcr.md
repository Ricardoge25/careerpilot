# 10 — Entrega continua: imagen en GHCR y deploy hook de Render (tarea 0.1.13)

Al integrar a `main`, el backend se construye una sola vez, se publica como imagen y Render la despliega. Ramas:
`ci/backend-delivery`, `feat/new-api-url`, `fix/netlify-ignore` y `docs/cd-note` (este apunte).

## 1. Qué cambió

| Elemento | Para qué sirve |
|---|---|
| `.github/workflows/ci.yml` → job `deliver-backend` | Construye la imagen, la sube a GHCR y llama al deploy hook. |
| Paquete `ghcr.io/ricardoge25/careerpilot-backend` | La imagen, con etiquetas `latest` y el SHA de cada commit. Es **público**. |
| Servicio `careerpilot-backend` en Render | Servicio de tipo *Existing Image* (Free): descarga la imagen en vez de compilar. |
| Secreto `RENDER_DEPLOY_HOOK_URL` (GitHub) | URL que ordena un despliegue en Render. |
| `frontend/src/environments/environment.ts` | `apiUrl` apunta al servicio nuevo. |
| `netlify.toml` | Corregido el `ignore` (ver §4). |

El servicio antiguo (`careerpilot-api`, que compilaba desde Git) se borró al terminar.

## 2. Flujo completo

1. Se integra un PR a `main`; GitHub dispara el workflow por el evento `push`.
2. Corren en paralelo `backend` y `frontend` (tests y build).
3. Si **ambos** pasan, arranca `deliver-backend` (`needs`), que solo corre en `main`.
4. Inicia sesión en GHCR con el `GITHUB_TOKEN` de esa ejecución (permiso `packages: write` solo en este job).
5. Construye la imagen con el `Dockerfile` de `backend/` y la publica con dos etiquetas: el SHA y `latest`.
6. Llama con `curl` al deploy hook añadiendo `imgURL=...:<SHA>`.
7. Render descarga **esa** imagen y arranca el contenedor; cuando `/api/health` responde, le pasa el tráfico.
8. Netlify, por su cuenta, publica el frontend si cambió `frontend/` o `netlify.toml`.

## 3. Conceptos

### Artefacto inmutable
Construir una vez y desplegar ese mismo resultado garantiza que producción ejecuta lo que se probó. Compilar
en cada entorno puede dar resultados distintos.

### Registro de contenedores
Un almacén de imágenes (GHCR, Docker Hub, **Amazon ECR**). El nombre completo incluye registro, dueño,
imagen y etiqueta: `ghcr.io/ricardoge25/careerpilot-backend:<etiqueta>`, siempre en minúsculas.
*Examen Cloud Practitioner:* ECR guarda las imágenes y ECS/Fargate las ejecuta.

### Etiqueta mutable e inmutable
`latest` se mueve con cada publicación; el SHA identifica un solo commit. Se despliega por SHA para poder
auditar y volver atrás.

### Permisos mínimos y secretos
El workflow general tiene `contents: read`; solo el job de entrega recibe `packages: write`. El
`GITHUB_TOKEN` es temporal, creado por ejecución. El deploy hook es un secreto: quien lo tenga puede lanzar
despliegues.

### Visibilidad de un paquete
Un paquete nuevo nace **privado** y no hereda la visibilidad del repositorio. Hacerlo público permite
descargarlo sin credenciales y no se puede revertir; es seguro aquí porque la imagen solo contiene el `.jar`
de un repositorio público.

## 4. Un error real: verificar el resultado, no el "verde"

Todo salió "bien": checks en verde, la página mostraba **Servidor: OK**. Pero el sitio seguía llamando al
**servicio antiguo**, que aún estaba vivo. Al revisar el JavaScript desplegado, el nombre del archivo
(`main-3AVYWZ73.js`) no había cambiado, así que Netlify no había publicado nada.

Causa: el `ignore` de `netlify.toml` se ejecuta dentro de `frontend/` y usaba rutas desde la raíz, de modo
que **siempre** omitía los builds. Los *deploy previews* "cancelados" eran la pista.

Lecciones:
- Una prueba que pasa no demuestra que lo desplegado sea lo nuevo; hay que mirar el artefacto (aquí, la URL
  dentro del bundle).
- Un servicio viejo que sigue vivo puede ocultar un fallo. Se borra **después** de comprobarlo.
- Una condición que decide "omitir" es peligrosa: si falla en silencio, nada se despliega y nadie se entera.

## 5. Comandos usados

| Comando | Qué hace |
|---|---|
| `gh secret set RENDER_DEPLOY_HOOK_URL` | Guarda un secreto del repo; el valor se pide por teclado. |
| `gh secret list` | Lista los nombres de los secretos (no los valores). |
| `gh run list` / `gh run view` | Consultan las ejecuciones del workflow. |
| `curl.exe -s -w ... <url>` | Llama a un endpoint y muestra datos como el código de estado. |

Git:
- [x] Una rama por cambio (`ci/`, `feat/`, `fix/`) y un PR para cada una.
- [ ] `git switch main`, `git pull`, `git switch -c docs/cd-note`, y luego `git add docs`, commit, push y PR.

## 6. Mini reto (15-30 min): `infra/docker/docker-compose.yml`

Es el primer trozo de la 0.2.1: levantar PostgreSQL con pgvector en local.

Pistas:
- Un servicio `db` con una imagen `pgvector/pgvector` (elige una etiqueta de PostgreSQL 17 en Docker Hub).
- Variables `POSTGRES_USER`, `POSTGRES_PASSWORD` y `POSTGRES_DB` con valores de **desarrollo**; si no son
  secretos reales, no hay problema en que queden en el archivo.
- Publica el puerto `5432` y usa un volumen con nombre para que los datos sobrevivan al reinicio.
- Comprueba con `docker compose -f infra/docker/docker-compose.yml up -d`; si ya tienes otro Postgres en el
  5432, mapea otro puerto del lado izquierdo (por ejemplo `5433:5432`).
- Commit sugerido: `build(infra): add local PostgreSQL with pgvector`.

## 7. Preguntas de entrevista

**1. ¿Qué diferencia hay entre entrega continua y despliegue continuo?**
> En la entrega continua cada cambio aprobado queda listo para desplegar, a veces con una aprobación manual.
> En el despliegue continuo se despliega solo, sin intervención. Aquí es despliegue continuo del backend: al
> integrar a `main` y pasar los tests, se publica y se despliega.

**2. ¿Por qué desplegar por el hash del commit y no solo por `latest`?**
> `latest` cambia con cada publicación, así que no dice qué versión corre ni permite volver a una concreta. El
> hash identifica una imagen inmutable: se puede auditar, reproducir y hacer *rollback*.

**3. Los checks estaban en verde pero la versión nueva no estaba desplegada. ¿Cómo lo detectaste?**
> Comprobando el artefacto en producción, no solo el estado de los jobs: el JavaScript publicado seguía con
> el mismo nombre y la URL antigua. Un despliegue se da por bueno cuando se verifica que lo servido es lo nuevo.
