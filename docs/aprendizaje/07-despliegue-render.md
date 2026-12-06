# 07 — El backend en producción: Render Free (tarea 0.1.10)

La API quedó publicada en <https://careerpilot-api-e842.onrender.com/api/health>. Rama:
`docs/deploy-render` (solo documentación; el despliegue no necesitó cambios de código).

## 1. Configuración del servicio

La configuración vive en el panel de Render, no en el repositorio. Esta tabla es su registro.

| Campo | Valor | Para qué sirve |
|---|---|---|
| Tipo | Web Service | Un proceso que atiende peticiones HTTP. |
| Name | `careerpilot-api` | Forma la URL; Render añadió el sufijo `-e842`. |
| Language | Docker | Construye con nuestro `Dockerfile`. |
| Branch | `main` | Rama que se despliega. |
| Region | Virginia u Ohio | Conviene tener cerca la base de datos (0.2.9). |
| Root Directory | `backend` | En un monorepo, indica qué carpeta construir. |
| Instance Type | Free | 0 USD. |
| Health Check Path | `/api/health` | Render comprueba que la versión nueva responde. |
| Auto-Deploy | Activado | Cambiará en la 0.1.13. |
| Variables de entorno | `CORS_ALLOWED_ORIGINS` | Se añadió en la 0.1.11 con la URL de Netlify. |

## 2. Del merge al request

Al desplegar:

1. Se integra un PR en `main`.
2. Render descarga el repositorio y ejecuta el `Dockerfile` de `backend/`.
3. Arranca el contenedor y le pasa el puerto en la variable `PORT`.
4. Cuando el *health check* responde bien, envía el tráfico a la versión nueva.

Al hacer un request:

1. `curl` o el navegador llaman por **HTTPS** a `onrender.com`.
2. Render termina el cifrado y reenvía la petición al contenedor.
3. Tomcat la entrega a `HealthController`, que responde `{"status":"UP"}`.

Comprobado el 2026-12-05: `/api/health` respondió `200` en 0,29 s con el servicio despierto, y
`/api/version` devolvió `0.0.1-SNAPSHOT`.

**Pendiente de medir:** el arranque en frío y la memoria en Render (ver apunte 08).

## 3. Límites del plan gratuito

Fuente: [Render, Deploy for Free](https://render.com/docs/free).

- El servicio se duerme tras 15 minutos sin tráfico y tarda cerca de un minuto en despertar.
- Hay 750 horas de instancia al mes **por workspace**, compartidas entre todos los servicios gratuitos.
- El ancho de banda y los minutos de build también se comparten. Con tarjeta registrada, el exceso se cobra.
- Los archivos escritos en el contenedor se pierden al dormirse o redesplegar.

## 4. Conceptos

### PaaS
En una *Platform as a Service* entregas el código o la imagen y la plataforma se encarga de servidores,
certificados y red.
*Examen Cloud Practitioner:* lo parecido en AWS es **Elastic Beanstalk** o **App Runner**. En **IaaS** (EC2)
administras tú el sistema operativo.

### Variables de entorno
La misma imagen funciona en tu equipo y en Render porque la configuración (puerto, orígenes, secretos) entra
desde fuera.

### Arranque en frío
Sin tráfico, la plataforma apaga el contenedor para ahorrar recursos. La siguiente petición espera a que
arranque la plataforma, la JVM y Spring. La interfaz debe avisarlo.

### Health check
Un endpoint barato que indica si la app puede atender. Evita sustituir una versión que funciona por una que no
arranca.

## 5. Comandos usados

| Comando | Qué hace |
|---|---|
| `curl.exe https://.../api/health` | Llama al endpoint publicado. |
| `curl.exe -s -w "...%{time_total}..." <url>` | Además muestra cuánto tardó. |

Git:
- [x] `git switch main`, `git pull` y `git switch -c docs/deploy-render`.
- [x] `git log --oneline -3`: los tres últimos commits, uno por línea.
- [ ] `git add docs`, `git commit`, `git push -u origin docs/deploy-render`, `gh pr create`.

## 6. Mini reto (15-30 min): primer job de CI del backend

Resuelto dentro de la 0.1.11 (el `netlify.toml`). El siguiente trozo real es la 0.1.12: un workflow de GitHub
Actions que ejecute los tests del backend en cada PR.

Pistas:
- Crea `.github/workflows/ci.yml` con `on: pull_request` y un job `backend` en `ubuntu-latest`.
- Pasos: `actions/checkout`, `actions/setup-java` (Temurin 21, `cache: maven`) y `./mvnw -B verify`.
- Usa `working-directory: backend` en el paso de Maven.
- El wrapper no es ejecutable en git: ya lo vimos en el `Dockerfile`, hace falta `chmod +x mvnw`.
- Commit sugerido: `ci: run backend tests on pull requests`.

## 7. Preguntas de entrevista

**1. ¿Qué es un arranque en frío y cómo se mitiga?**
> Es la demora de la primera petición cuando la plataforma tiene que arrancar una instancia apagada. Se mitiga
> con instancias siempre activas (de pago), reduciendo el tiempo de arranque y avisando en la interfaz.

**2. ¿Por qué la aplicación lee el puerto de una variable de entorno?**
> Porque la plataforma decide en qué puerto espera el tráfico. Leer la configuración del entorno permite usar
> la misma imagen en distintos lugares sin recompilar.

**3. ¿Para qué sirve un health check en un despliegue?**
> La plataforma lo usa para saber si la instancia nueva está lista antes de enviarle tráfico y para detectar
> instancias que dejaron de responder.
