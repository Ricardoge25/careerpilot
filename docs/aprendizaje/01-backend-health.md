# 01 — Backend Spring Boot y endpoint `/api/health` (tarea 0.1.4)

Primer código real de CareerPilot: generamos el backend con Spring Initializr, lo arrancamos y creamos nuestro
primer endpoint REST. Rama: `feat/backend-health`.

## 1. Archivos nuevos y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `backend/pom.xml` | La "receta" de Maven: coordenadas del proyecto, versión de Java (21), dependencias (*starters*) y el plugin que empaqueta el `.jar`. Hereda de `spring-boot-starter-parent` 4.1.3, que fija versiones compatibles de cientos de librerías. |
| `backend/mvnw`, `mvnw.cmd` | **Maven Wrapper**: scripts que descargan y usan la versión exacta de Maven del proyecto (3.10.2) sin instalarlo en el equipo. `mvnw` para Linux/Mac, `mvnw.cmd` para Windows. |
| `backend/.mvn/wrapper/maven-wrapper.properties` | Dice qué versión de Maven descarga el wrapper. |
| `backend/src/main/java/com/careerpilot/BackendApplication.java` | Punto de entrada: el `main` que enciende Spring. Lleva `@SpringBootApplication`. |
| `backend/src/main/resources/application.yaml` | Configuración de la app (por ahora solo el nombre). Aquí irán puerto, BD y proveedor de IA. |
| `backend/src/test/java/com/careerpilot/BackendApplicationTests.java` | Test de "¿enciende?": `@SpringBootTest` arranca la app completa. |
| `backend/src/main/java/com/careerpilot/common/health/HealthResponse.java` | El DTO (`record`) que viaja como JSON: `{"status":"UP"}`. |
| `backend/src/main/java/com/careerpilot/common/health/HealthController.java` | Nuestro primer `@RestController`: atiende `GET /api/health`. |
| `backend/.gitignore`, `.gitattributes` | Ignorar `target/`, `.idea/`, `HELP.md`; normalizar finales de línea. |
| `docs/adr/0006-spring-boot-4-1-3.md` | Por qué usamos Spring Boot 4.1.3 y no la 4.2.0. |

## 2. Flujo completo de un request

`curl.exe http://localhost:8080/api/health` (más adelante, el `HttpClient` de Angular hará lo mismo):

1. El cliente envía `GET /api/health` por HTTP al puerto 8080.
2. **Tomcat** (servidor web embebido en el `.jar`) recibe la petición.
3. El `DispatcherServlet` de Spring MVC busca qué método atiende `GET /api/health`. Al arrancar, Spring
   escaneó `com.careerpilot`, encontró `HealthController` y registró la ruta
   (`@RequestMapping("/api")` + `@GetMapping("/health")`).
4. Spring llama a `health()`, que devuelve `new HealthResponse("UP")`.
5. **Jackson** convierte el record en JSON: `{"status":"UP"}`.
6. Tomcat responde con `200 OK` y `Content-Type: application/json`.

Aún no hay base de datos: cuando la haya (v0.2), el flujo será controller → service → repository → PostgreSQL.

## 3. Conceptos

### Maven y el `pom.xml`
Maven es la herramienta de *build*: descarga dependencias, compila, corre tests y empaqueta. Las
dependencias se declaran en el `pom.xml`; las versiones las decide el *parent* de Spring Boot.
`<scope>test</scope>` significa "solo existe al correr tests, no va al `.jar` final".
*Curso relacionado:* Java — gestión de proyectos y dependencias.

### Starters
Un *starter* es un paquete de dependencias para un propósito. `spring-boot-starter-webmvc` trae Spring MVC,
Tomcat y Jackson. (En Spring Boot 4 se llama `webmvc`; en la 3.x era `web`.)

### Anotaciones
Etiquetas que Spring lee para decidir qué hacer. `@SpringBootApplication` = configuración + auto-configuración
+ escaneo de componentes. `@RestController` = "esta clase atiende peticiones HTTP y devuelve datos (JSON)".
`@GetMapping` = "este método responde a GET en esta ruta".

### Inversión de Control (IoC) y *beans*
Tú no haces `new HealthController()`: Spring crea los objetos (*beans*) y los gestiona. Más adelante pedirás
colaboradores por constructor (*inyección de dependencias*) y Spring te los entregará.
*Analogía:* pides el plato en el restaurante; no entras a la cocina.

### `record` como DTO
Clase inmutable para transportar datos. `public record HealthResponse(String status) {}` genera campo,
constructor, `status()`, `equals`, `hashCode` y `toString`. Encaja con lo que ya sabes de programación funcional.

### Auto-configuración
Spring Boot mira las librerías del *classpath* y se configura solo: ve Tomcat → levanta un servidor web.

### `/api/health` vs `/actuator/health`
- `/api/health` es **nuestro**, parte de la API pública (el frontend lo usará para saber si Render "despertó").
- `/actuator/health` es de **Spring Actuator**, para operación y monitoreo (puede revisar BD, disco…). En
  producción no se expone todo Actuator.

### Variables de entorno que "se congelan" (lección de esta sesión)
Cada programa recibe una **copia** de las variables de entorno al abrirse y no se actualiza. Instalamos
Temurin 21 y Windows ya tenía `JAVA_HOME` correcto, pero la terminal (abierta antes) seguía con el JDK 20:
`mvnw -v` mostraba Java 20. Solución: reiniciar el programa, o en esa ventana
`$env:JAVA_HOME = [Environment]::GetEnvironmentVariable('JAVA_HOME','User')`.

### IntelliJ y el Maven wrapper (lección de esta sesión)
IntelliJ falló al importar con `No implementation for ArtifactHandlerManager was bound` al usar el wrapper
(Maven 3.10.2): su integración de Maven no es compatible con esa versión muy reciente. Se resolvió en
*Settings → Build Tools → Maven → Maven home path → Bundled (Maven 3)*. La terminal y la CI siguen usando
`mvnw`. Moraleja: el IDE y la línea de comandos pueden usar herramientas distintas; sabe cuál usa cada uno.

### Ruta de paquetes en Java
`package com.careerpilot.common.health;` debe coincidir con la carpeta. `@ComponentScan` solo busca en
`com.careerpilot` y subpaquetes: una clase fuera de ahí no la ve Spring.

## 4. Comandos usados

| Comando | Qué hace |
|---|---|
| `.\mvnw.cmd -v` | Muestra la versión de Maven **y el Java que usará**. Siempre verifícalo. |
| `.\mvnw.cmd spring-boot:run` | Compila y arranca la API en `localhost:8080`. Ctrl + C la detiene. |
| `curl.exe -i http://localhost:8080/api/health` | Hace GET y muestra cabeceras (`-i`) y cuerpo. Usamos `curl.exe` porque `curl` en PowerShell 5.1 es un alias de otro comando. |

Comandos de git de esta tarea (primera vez que aparecen), todos usados al integrar el PR #1:
- [x] `git switch -c feat/backend-health` (crear y cambiar de rama)
- [x] `git add` / `git commit`
- [x] `git push -u origin feat/backend-health`
- [x] `gh pr create`

## 5. Mini reto (15-30 min) ✅ completado (rama `feat/backend-version`)

Archivos que resultaron: `common/health/VersionResponse.java`, `common/health/VersionController.java` y la
clave `app.version` en `application.yaml`.

Lecciones al resolverlo:
- El marcador de `@Value` necesita llaves: `"${app.version}"`. Sin ellas (`"$app.version"`) Spring entrega el
  texto literal y **no falla al arrancar**.
- La clave debe coincidir con la jerarquía del YAML (`app:` → `version:` = `app.version`).
- Con campos `final`, el constructor debe asignarlos (`this.version = version;`) o no compila.

Enunciado original:

**Crea `GET /api/version`** que devuelva `{"name":"careerpilot-backend","version":"0.0.1-SNAPSHOT"}`.

Pistas:
- Crea un `record VersionResponse(String name, String version)` en el mismo paquete.
- Puedes inyectar valores de `application.yaml` con `@Value("${spring.application.name}")` en un
  **constructor** del controlador (así practicas inyección de dependencias).
- Para la versión, ponla tú en `application.yaml` (p. ej. `app.version: 0.0.1`) y léela igual.
- Verifica con `curl.exe` y compara con `/api/health`. Commit sugerido: `feat(backend): add version endpoint`
  (en una rama propia, p. ej. `feat/backend-version`).
- Bonus: ¿qué pasa si escribes mal la clave en `@Value`? Lee el error del arranque.

## 6. Preguntas de entrevista

**1. ¿Qué hace `@SpringBootApplication`?**
> Es una anotación compuesta de `@SpringBootConfiguration` (clase de configuración), `@EnableAutoConfiguration`
> (configura Spring según las librerías del classpath) y `@ComponentScan` (busca componentes en el paquete de la
> clase y sus subpaquetes). Por eso el código debe vivir bajo el paquete de la clase principal.

**2. ¿Qué es la inversión de control y la inyección de dependencias?**
> IoC significa que el framework, no tu código, crea y gestiona los objetos (*beans*) y controla su ciclo de
> vida. La inyección de dependencias es el mecanismo: declaras lo que necesitas (normalmente por constructor) y
> Spring te lo entrega. Facilita testear con dobles y cambiar implementaciones sin tocar a quien las usa.

**3. ¿Para qué sirve el Maven Wrapper y por qué se sube al repositorio?**
> Descarga y ejecuta la versión exacta de Maven que declara el proyecto, así todos (desarrolladores, CI,
> Docker) construyen igual sin instalar Maven. Se versiona `mvnw`, `mvnw.cmd` y `.mvn/wrapper/` para que un
> clon nuevo compile con un solo comando. No se versiona `target/`, que es salida generada.
