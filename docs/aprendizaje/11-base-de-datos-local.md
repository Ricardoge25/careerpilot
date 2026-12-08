# 11 — Base de datos local: PostgreSQL 17 + pgvector con Docker Compose (tarea 0.2.1)

Rama: `feat/local-database`.

## 1. Archivos nuevos

| Archivo | Para qué sirve |
|---|---|
| `infra/docker/docker-compose.yml` | Describe la base local: imagen, variables, puerto, volumen y healthcheck. |
| `infra/docker/init/01-extensions.sql` | Activa la extensión `vector` al crear la base por primera vez. |
| `infra/docker/.env.example` | Plantilla de variables, con valores falsos. Se sube a git. |
| `infra/docker/.env` | Tus valores reales. **No** se sube (regla `.env` de `.gitignore`). |

Se borró `infra/.gitkeep`: solo servía para que git conservara la carpeta vacía.

## 2. El mapa de la persistencia (v0.2)

```mermaid
flowchart TD
  A["Código Java: UserRepository.save(user)"] --> B["Spring Data JPA: genera el repositorio"]
  B --> C["Hibernate (implementa JPA): objeto → SQL"]
  C --> D["JDBC + driver postgresql + pool HikariCP"]
  D --> E[("PostgreSQL + pgvector")]
  F["Flyway: crea y versiona las tablas"] --> E
```

| Tecnología | Qué es | Para qué en CareerPilot |
|---|---|---|
| PostgreSQL | Base de datos relacional (tablas y SQL). | Usuarios, postulaciones y fragmentos del CV. |
| pgvector | Extensión que añade el tipo `vector` y mide distancias. | Buscar fragmentos del CV por significado (v0.4). |
| JPA | Especificación: anotaciones y reglas para mapear clases a tablas. | La "interfaz" contra la que programamos. |
| Hibernate | Implementación de JPA que genera el SQL (ORM). | Hace el trabajo real. |
| Spring Data JPA | Genera repositorios a partir de interfaces. | Menos código repetitivo. |
| Flyway | Control de versiones del esquema con archivos SQL. | Mismas tablas en local, CI y producción. |
| Testcontainers | Levanta contenedores temporales en los tests. | Probar contra PostgreSQL real, no contra H2. |
| Neon | PostgreSQL en la nube con plan gratuito. | Base de producción (0.2.9). |

## 3. Qué ocurre con `docker compose up -d`

Todavía no hay request desde Angular; este es el flujo de arranque de la base.

1. Compose lee el YAML y el `.env` que está en su **misma carpeta**.
2. Descarga la imagen `pgvector/pgvector:0.8.7-pg17` (solo la primera vez).
3. Crea la red `careerpilot_default` y el volumen `careerpilot_pgdata`.
4. Arranca el contenedor y publica el puerto **5433** del equipo hacia el 5432 interno.
5. Si el volumen está **vacío**, PostgreSQL crea la base y ejecuta los scripts de `init/`.
6. El healthcheck llama a `pg_isready` cada 5 s hasta marcarlo como `healthy`.

## 4. Conceptos

- **Docker Compose:** contenedores descritos en un archivo. Es infraestructura como código en pequeño.
- **Puertos `host:contenedor`:** `5433:5432`. Se usó 5433 porque el 5432 ya lo ocupa un PostgreSQL instalado
  en Windows.
- **Volumen con nombre:** guarda los datos fuera del contenedor. `down` lo conserva; `down -v` lo borra.
- **Versión fijada:** `0.8.7-pg17` en vez de `latest`, para que la base sea igual en todas partes.
- **Extensión:** `CREATE EXTENSION vector` activa la función en **esa** base de datos.
- **Variables:** `${VAR:-valor}` usa un valor por defecto; `${VAR:?mensaje}` obliga a definirla; `$$` evita que
  Compose sustituya la variable.
- *Examen Cloud Practitioner:* el equivalente administrado sería **Amazon RDS** o **Aurora**: AWS se ocupa de
  parches y copias de seguridad (modelo de responsabilidad compartida).

## 5. Dos errores reales

### El contenedor "arrancó" pero no estaba corriendo
El script decía `CREATE EXTENSIONS` (en plural). `up -d` respondió `Started`, pero PostgreSQL ejecutó el
script, falló y salió con `Exited (3)`. `ps` salía vacío y `exec` decía `is not running`.

- Diagnóstico: `docker logs careerpilot-postgres` mostró la línea exacta.
- Corregir el archivo no bastaba: los scripts de `init/` solo corren con el volumen vacío. Hubo que ejecutar
  `down -v` (seguro porque no había datos) y volver a levantar.

### Un `$` en la contraseña
El aviso `The "..." variable is not set` salió porque Compose interpretó lo que seguía al `$` como una
variable y recortó la contraseña. Solución: contraseña local solo con letras y números. El aviso además
imprime parte del secreto, así que conviene no pegar esa salida en sitios públicos.

## 6. Comandos

```powershell
docker compose -f infra/docker/docker-compose.yml up -d      # levantar
docker compose -f infra/docker/docker-compose.yml ps         # estado
docker compose -f infra/docker/docker-compose.yml down       # apagar (conserva los datos)
docker compose -f infra/docker/docker-compose.yml down -v    # apagar y BORRAR los datos
docker logs careerpilot-postgres                             # ver por qué falló
docker exec -it careerpilot-postgres psql -U careerpilot -d careerpilot   # consola SQL (salir: \q)
```

Git nuevo en esta tarea: `git rm <archivo>` borra el archivo del disco y deja el borrado preparado para el
commit.

## 7. Mini reto (opcional, 15-30 min)

Antes de la migración `V1`, escribe a mano en `psql` el `CREATE TABLE users` que crees que necesitamos
(`id`, `email`, `password_hash`, `created_at`) y compáralo con la migración de la 0.2.2.
Pistas: `BIGINT GENERATED ALWAYS AS IDENTITY`, `UNIQUE`, `NOT NULL`, `TIMESTAMPTZ`. Borra la tabla al terminar
(`DROP TABLE users;`) para que Flyway parta de cero.

## 8. Preguntas de entrevista

**1. ¿Qué diferencia hay entre una imagen, un contenedor y un volumen?**
La imagen es la plantilla inmutable; el contenedor es una ejecución de esa imagen y es desechable; el volumen
guarda datos que deben sobrevivir al contenedor.

**2. ¿Por qué no usar la etiqueta `latest` para una base de datos?**
Porque puede cambiar de versión sin avisar, incluso de versión mayor, y los datos del volumen podrían no ser
compatibles. Fijar la versión hace el entorno reproducible.

**3. ¿Por qué pgvector y no una base vectorial dedicada?**
Con este volumen de datos basta: una sola base para datos relacionales y vectores, filtros por usuario con
SQL normal y sin costo extra. Una base dedicada se justificaría con millones de vectores o requisitos de
búsqueda especiales.
