# 06 — El backend en un contenedor: Dockerfile multi-stage (tarea 0.1.9)

Empaquetamos la API en una imagen que arranca con **512 MB**, el límite de Render Free. Rama:
`feat/backend-docker`.

## 1. Archivos y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `backend/Dockerfile` | Receta de la imagen: compila con el JDK y ejecuta con el JRE. |
| `backend/.dockerignore` | Lo que no se envía a Docker: `target/`, `.idea/`, `.env`. |
| `backend/src/main/resources/application.yaml` | `server.port: ${PORT:8080}`: el puerto lo decide la plataforma. |

## 2. Del código al request

Al construir (`docker build`):

1. Docker envía la carpeta `backend/` (sin lo que excluye `.dockerignore`).
2. **Etapa `build`:** descarga las dependencias, compila el `.jar` y lo separa en capas.
3. **Etapa final:** parte de una imagen solo con JRE y copia esas capas. La etapa `build` no se incluye.

Al ejecutar (`docker run`):

1. La JVM lee `JAVA_TOOL_OPTIONS` y arranca la app como el usuario `spring`.
2. `curl.exe http://localhost:8080/api/health` llega al puerto 8080 de tu equipo.
3. `-p 8080:8080` lo reenvía al puerto 8080 del contenedor.
4. Tomcat entrega la petición a `HealthController`, que responde `{"status":"UP"}`.

## 3. Resultados medidos

| Medida | Valor |
|---|---|
| Arranque (`Started BackendApplication`) | 10,9 s |
| Memoria en reposo | 150-160 MiB de 512 MiB |
| *Heap* máximo | 360 MiB |
| Tamaño de la imagen | 498 MB |

La memoria subirá cuando añadamos base de datos, seguridad e IA: habrá que volver a medir.

## 4. Conceptos

### Imagen y contenedor
Una **imagen** es una plantilla de solo lectura; un **contenedor** es una ejecución de esa imagen. En Java:
clase y objeto.

### Capas y caché
Cada instrucción crea una capa y Docker la reutiliza si nada cambió. Por eso copiamos `pom.xml` antes que
`src/`: si solo cambias código, no se descargan de nuevo las dependencias. `extract --layers` aplica la misma
idea al `.jar`: las librerías (pesadas, cambian poco) van separadas de tu código.

### Multi-stage
El JDK, Maven y el código fuente solo hacen falta para compilar. La imagen final es más pequeña y expone menos
herramientas a un posible atacante.

### La JVM y la memoria
| Opción | Efecto |
|---|---|
| `-XX:MaxRAMPercentage=70` | El *heap* usa como máximo el 70 % de la memoria del contenedor. |
| `-XX:+UseSerialGC` | Recolector de basura de un solo hilo, con poco consumo propio. |
| `-XX:+ExitOnOutOfMemoryError` | Ante falta de memoria, el proceso termina y la plataforma lo reinicia. |

El 30 % restante es para *metaspace* (clases), pilas de hilos y memoria nativa.

### Usuario sin privilegios
Sin `USER spring`, la app correría como `root`. Es el principio de **mínimo privilegio**.

*Examen Cloud Practitioner:* una imagen se guardaría en **Amazon ECR** y se ejecutaría en **Amazon ECS** o
**EKS**, con servidores propios (EC2) o sin administrarlos (**AWS Fargate**).

## 5. Comandos usados

| Comando | Qué hace |
|---|---|
| `docker build -t careerpilot-backend .` | Construye la imagen con la carpeta actual y le pone nombre. |
| `docker run -d --name careerpilot-api -m 512m -p 8080:8080 careerpilot-backend` | Arranca en segundo plano, con límite de memoria y puerto publicado. |
| `docker logs careerpilot-api` | Muestra la salida de la app. |
| `docker stats careerpilot-api --no-stream` | Una foto del consumo. |
| `docker image ls` | Lista las imágenes locales. |
| `docker tag <origen> <nuevo>` | Añade otro nombre a una imagen. |
| `docker rmi <nombre>` | Quita un nombre (y la imagen, si era el último). |
| `docker rm -f careerpilot-api` | Detiene y borra el contenedor. |

Git:
- [x] `git pull` y `git switch -c feat/backend-docker`.
- [ ] `git add backend docs` y `git status --short`.
- [ ] `git commit`, `git push -u origin feat/backend-docker`, `gh pr create`.

## 6. Mini reto (15-30 min): `backend/.env.example`

En la 0.1.10 hay que declarar variables de entorno en Render. Documéntalas antes.

Pistas:
- Crea `backend/.env.example` con `PORT` y `CORS_ALLOWED_ORIGINS`, con un comentario (`#`) por variable.
- Usa solo valores de ejemplo, nunca secretos.
- Pruébalo: borra el contenedor anterior y arranca con `--env-file .env.example`.
- Si cambias `PORT=9090`, ¿qué debes cambiar en `-p`?
- Comprueba con `git status --short` que el archivo aparece (no debe estar ignorado).
- Commit sugerido: `docs(backend): document environment variables`.

## 7. Preguntas de entrevista

**1. ¿Qué ventaja tiene un build multi-stage?**
> Separa las herramientas de compilación de la imagen que se ejecuta. El resultado pesa menos, se descarga más
> rápido y tiene menos superficie de ataque, sin necesitar compilar fuera de Docker.

**2. ¿Por qué importa el orden de las instrucciones en un Dockerfile?**
> Porque la caché se invalida desde la primera capa que cambia. Lo estable (dependencias) va primero y lo que
> cambia a menudo (código) al final.

**3. ¿Cómo gestiona la JVM la memoria dentro de un contenedor?**
> La JVM detecta el límite del contenedor y calcula el *heap* a partir de él. `MaxRAMPercentage` ajusta esa
> fracción. Hay que dejar margen para la memoria fuera del *heap*; si el total supera el límite, el sistema
> mata el proceso.
