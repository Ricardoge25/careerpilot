# 12 — JPA, Flyway y Testcontainers: la tabla de usuarios (tareas 0.2.2 y 0.2.3)

Rama: `feat/users-schema`. Se hicieron juntas porque, al añadir JPA, el test que arranca la app completa ya
necesita una base de datos. El mapa de tecnologías está en el [apunte 11](11-base-de-datos-local.md).

## 1. Qué hace cada archivo

| Archivo | Para qué sirve |
|---|---|
| `backend/pom.xml` | Añade JPA, Flyway, el driver de PostgreSQL y las librerías de test. |
| `application.yaml` | `ddl-auto: validate` (Hibernate no cambia tablas) y `open-in-view: false`. |
| `application-dev.yaml` | Perfil `dev`: URL y credenciales de la base local, leídas de `infra/docker/.env`. |
| `db/migration/V1__create_users.sql` | Primera migración: tabla `users`. |
| `auth/User.java` | Entidad JPA: un objeto es una fila de `users`. |
| `auth/UserRepository.java` | Interfaz de acceso a datos; Spring Data genera su implementación. |
| `TestcontainersConfiguration.java` | PostgreSQL desechable para los tests. |
| `auth/UserRepositoryTest.java` | Prueba guardar, buscar por email y rechazar duplicados. |
| `BackendApplicationTests.java` | Ahora importa el contenedor para poder arrancar. |

Las versiones de las librerías no se escriben: las fija el **BOM** de Spring Boot 4.1.3.

## 2. Flujo

Todavía no hay endpoint, así que el recorrido empieza en el arranque y en un test.

**Arranque con el perfil `dev`:**
1. Spring lee `application.yaml` y `application-dev.yaml`.
2. HikariCP abre el pool de conexiones contra `localhost:5433`.
3. Flyway compara `db/migration` con la tabla `flyway_schema_history` y aplica lo pendiente.
4. Hibernate valida que cada entidad coincida con su tabla.
5. Spring Data crea la implementación de `UserRepository` y arranca Tomcat.

**Guardar un usuario:** `saveAndFlush(user)` → Spring Data → Hibernate genera `insert into users …` → driver
JDBC → PostgreSQL comprueba las restricciones → devuelve el `id` generado.

**Test:** Testcontainers crea un PostgreSQL vacío en un puerto aleatorio → `@ServiceConnection` entrega la
conexión a Spring → Flyway → Hibernate → test → rollback → el contenedor se elimina.

## 3. Conceptos

- **Migración versionada:** cada cambio de esquema es un archivo nuevo. Flyway guarda su *checksum*; editar
  una migración ya aplicada impide arrancar.
- **Entidad:** clase con `@Entity`. No es un `record` porque JPA necesita un constructor sin argumentos.
- **Repositorio derivado:** `findByEmail` se traduce a `where email = ?` solo por el nombre.
- **`Optional`:** obliga a tratar el caso "no encontrado".
- **Restricción en la base:** `UNIQUE` protege incluso ante peticiones simultáneas.
- **Perfil:** configuración que solo se activa al pedirlo (`-Dspring-boot.run.profiles=dev`).
- **Autoconfiguración:** Spring Boot configura lo que encuentra en el proyecto; se puede excluir.
- **Test slice:** `@DataJpaTest` carga solo la capa de datos y revierte cada test.
- **`save` vs `saveAndFlush`:** `flush` envía el SQL en el momento; así el error de duplicado ocurre dentro
  de la línea que se está comprobando.
- *Examen Cloud Practitioner:* en AWS la base sería **Amazon RDS** y las credenciales irían en **Secrets
  Manager**, no en archivos.

## 4. Producción sin base de datos (temporal)

Neon llega en la 0.2.9. Hasta entonces Render tiene la variable `SPRING_AUTOCONFIGURE_EXCLUDE`, que apaga
`DataSource`, `Flyway`, `HibernateJpa` y `DataJpaRepositories`. Se probó antes en local ejecutando el `.jar`
sin perfil. **Hay que borrarla en la 0.2.9**, y la 0.2.9 debe ir antes de integrar la 0.2.4, que ya usará el
repositorio.

## 5. Errores reales de la sesión

| Síntoma | Causa | Arreglo |
|---|---|---|
| `Failed to configure a DataSource` | `run.profile=dev` en vez de `run.profiles=dev`: el perfil no se activó. | Mirar la línea `profile is active` del log. |
| `No migrations found` | La carpeta era `db/migrations`; Flyway busca `db/migration`. | Renombrar. |
| El job de entrega falló al construir la imagen | No se pudo descargar Maven (fallo de red pasajero). | `gh run rerun <id> --failed`. |

Git/GitHub nuevo: `gh run rerun <id> --failed` repite solo los jobs fallidos de una ejecución.

## 6. Para la v0.4

`CREATE EXTENSION vector` está en `infra/docker/init/`, que solo usa la base local. Neon y los contenedores de
test no ejecutan ese script, así que la extensión deberá activarse con una **migración de Flyway** antes de
crear columnas `vector`.

## 7. Mini reto (opcional, 15-30 min)

La 0.2.4 necesita saber si un email ya está registrado. Añade `existsByEmail(String email)` a
`UserRepository` y un test que cubra los dos casos.
Pistas: el tipo de retorno es `boolean`; no hay que escribir ninguna consulta.

## 8. Preguntas de entrevista

**1. ¿Qué diferencia hay entre JPA, Hibernate y Spring Data JPA?**
JPA es la especificación (anotaciones y contrato); Hibernate la implementa y genera el SQL; Spring Data JPA
añade encima repositorios generados a partir de interfaces.

**2. ¿Por qué usar Flyway en vez de `ddl-auto=update`?**
Porque los cambios quedan versionados, revisables y repetibles en todos los entornos. `update` no maneja bien
renombrados ni migración de datos y no deja historial.

**3. ¿Por qué probar con Testcontainers y no con H2?**
Porque H2 no es PostgreSQL: cambian el SQL, los tipos y las extensiones. Con Testcontainers se prueba contra
el mismo motor que se usa en producción, a cambio de tests algo más lentos y de necesitar Docker.
