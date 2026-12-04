# 02 — Primer test: `@WebMvcTest` de `/api/health` (tarea 0.1.5)

Escribimos el primer test propio de CareerPilot: comprueba que `GET /api/health` responde `200` con
`{"status":"UP"}`, sin arrancar un servidor real. Rama: `feat/health-test`.

## 1. Archivos nuevos y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `backend/src/test/java/com/careerpilot/common/health/HealthControllerTest.java` | Test del controlador con `@WebMvcTest` + `MockMvc`. Vive en el **mismo paquete** que `HealthController`, pero bajo `src/test/java`, así que no entra en el `.jar` final. |
| `docs/aprendizaje/02-primer-test.md` | Este apunte. |

No se modificó el `pom.xml`: `spring-boot-starter-webmvc-test` ya venía de Initializr y trae JUnit 5,
Mockito, AssertJ, JsonPath y `MockMvc`.

El código del test, con sus tres bloques AAA:

```java
@WebMvcTest(HealthController.class)
class HealthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void healthReturnsStatusUp() throws Exception {
    // Arrange
    RequestBuilder request = get("/api/health");
    // Act
    var result = mockMvc.perform(request);
    // Assert
    result
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.status").value("UP"));
  }
}
```

## 2. Flujo completo de un test

`.\mvnw.cmd test` → resultado verde o rojo:

1. Maven compila `src/main/java` (fase *compile*) y luego `src/test/java` (fase *test-compile*).
2. En la fase *test*, el plugin **Surefire** busca clases `*Test`/`*Tests` y se las pasa a **JUnit 5**.
3. JUnit ve `@WebMvcTest` y deja que Spring prepare un **contexto reducido**: solo la capa web
   (`HealthController`, conversión a JSON con Jackson, manejo de errores). Sin Tomcat y sin puerto 8080.
   Para encontrar la configuración, Spring sube por los paquetes hasta dar con `BackendApplication`.
4. Spring inyecta el `MockMvc` en el campo con `@Autowired`.
5. JUnit ejecuta el método `@Test`:
   - **Arrange:** `get("/api/health")` describe la petición.
   - **Act:** `mockMvc.perform(...)` la entrega directamente al `DispatcherServlet`, que llama a
     `health()` y Jackson convierte el `record` en `{"status":"UP"}`. Todo ocurre en memoria.
   - **Assert:** cada `andExpect` comprueba algo. Si una falla, lanza `AssertionError` y el test queda en rojo.
6. Surefire resume el resultado (`Tests run: 2, Failures: 0…`) y Maven dice `BUILD SUCCESS` o `BUILD FAILURE`.

Comparado con el request real del apunte 01: el mismo camino desde el `DispatcherServlet`, pero sin
Tomcat ni red.

## 3. Conceptos

### JUnit 5 (Jupiter)
El framework que ejecuta los tests. `@Test` marca un caso de prueba; el método es `void`: **pasa** si termina
sin excepción y **falla** si alguna aserción lanza un error. El import correcto es `org.junit.jupiter.api.Test`
(`org.junit.Test` es JUnit 4). Clases y métodos pueden ser de paquete (sin `public`).
*Curso relacionado:* Java — testing unitario.

### Patrón AAA (Arrange-Act-Assert)
Estructura estándar de un test: **preparar** los datos, **actuar** (llamar a lo que se prueba) y **comprobar**
el resultado. Hace que cualquier test se lea igual, aunque sea largo.

### Test slices: `@WebMvcTest` vs `@SpringBootTest`
| | `@WebMvcTest` | `@SpringBootTest` |
|---|---|---|
| Qué arranca | Solo la capa web (controladores, Jackson, advice, filtros) | La app entera |
| Velocidad | Rápido | Más lento |
| Uso típico | Probar un controlador aislado (sus colaboradores, con `@MockitoBean`) | Tests de integración, "¿enciende?" |
| En el proyecto | `HealthControllerTest` | `BackendApplicationTests` |

### `MockMvc`
"Navegador falso" de Spring: ejecuta peticiones contra el `DispatcherServlet` sin servidor HTTP real.
`perform` envía; `andExpect` comprueba. Los *matchers* se importan con `import static` para que el test
se lea como una frase: `status().isOk()`, `content().contentType(...)`, `jsonPath("$.status").value("UP")`.

### JsonPath
Mini lenguaje para señalar partes de un JSON: `$` es la raíz y `$.status` es el campo `status`. Para
JSON anidado: `$.user.email`, `$.items[0].name`.

### Cambio de paquetes en Spring Boot 4 (lección de esta sesión)
En Boot 4 el soporte de tests se dividió por módulos: `@WebMvcTest` vive en `spring-boot-webmvc-test` y su import es
`org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`. En Boot 3 era
`org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest`. **Moraleja:** los ejemplos de
internet (y la memoria) pueden estar desactualizados. Verifica en la documentación oficial o en el propio jar.

### Ver fallar un test
Un test que nunca viste en rojo podría pasar siempre (*falso verde*). Cambiamos `"UP"` por `"DOWN"` y Maven
respondió `JSON path "$.status" expected:<DOWN> but was:<UP>`, con el archivo y la línea. Diferencia clave:
- **Failure**: una aserción no se cumplió (el código hace algo distinto de lo esperado).
- **Error**: excepción inesperada antes de comprobar (p. ej. `NullPointerException`, contexto que no arranca).

Un solo test fallido provoca `BUILD FAILURE`: es lo que en la 0.1.12 bloqueará un PR en CI.

## 4. Comandos usados

| Comando | Qué hace |
|---|---|
| `New-Item -ItemType Directory -Force <ruta>` | Crea una carpeta (y las intermedias que falten) en PowerShell. |
| `Test-Path <ruta>` | Devuelve `True`/`False` según exista la ruta. |
| `.\mvnw.cmd test` | Compila y ejecuta todos los tests con Surefire. |
| `.\mvnw.cmd test -Dtest=HealthControllerTest` | Ejecuta solo esa clase de test (`-D` pasa una propiedad a Maven). |

Comandos de git (🆕 = primera vez en el proyecto):
- [x] `git switch main` + `git pull`: volver a `main` y traer lo último de GitHub.
- [x] `git switch -c feat/health-test`: crear la rama y cambiarse a ella.
- [x] 🆕 `git add <ruta concreta>`: preparar **solo** ese archivo (más seguro que `git add .`).
- [x] 🆕 `git diff --staged`: ver exactamente lo que entrará en el commit (salir del paginador con `q`).
- [x] `git commit -m "test(health): add WebMvcTest for health endpoint"`: tipo `test` porque solo añade tests.
- [x] 🆕 `git log --oneline -3`: últimos 3 commits, uno por línea.
- [x] `git push -u origin feat/health-test` y `gh pr create` (PR #2, integrado).
- [x] 🆕 `git diff --staged --stat`: resumen de archivos y líneas preparados.
- [x] 🆕 `git branch -d <rama>`: borrar una rama local ya integrada (opcional).

## 5. Mini reto (15-30 min) ✅ completado (rama `feat/backend-version`)

Se aplicó `MockMvcTester` al endpoint nuevo `/api/version`, en `VersionControllerTest.java`, en vez de duplicar
el test de health. `mvnw test` → 3 tests, `BUILD SUCCESS`.

| | `MockMvc` (`HealthControllerTest`) | `MockMvcTester` (`VersionControllerTest`) |
|---|---|---|
| Petición | `mockMvc.perform(get(...))` | `mvc.get().uri(...).exchange()` |
| Comprobación | `.andExpect(status().isOk())` | `assertThat(result).hasStatusOk()` |
| JSON | `jsonPath("$.status").value(...)` | `bodyJson().extractingPath("$.name").isEqualTo(...)` |
| Imports estáticos | Varios | Solo `assertThat` |
| `throws Exception` | Necesario | No hace falta |

Para los próximos tests del proyecto se puede usar cualquiera de los dos; conviene reconocer ambos.

Enunciado original:

**Reescribe el test con `MockMvcTester` (estilo AssertJ)**, la alternativa moderna que Spring Boot también
autoconfigura en `@WebMvcTest`. Crea un segundo método en la misma clase, no borres el primero.

Pistas:
- Inyecta `@Autowired private MockMvcTester mvc;` (paquete `org.springframework.test.web.servlet.assertj`).
- `import static org.assertj.core.api.Assertions.assertThat;`
- Forma general: `assertThat(mvc.get().uri("/api/health")).hasStatusOk()...`
- Busca en la documentación de Spring Framework (sección *MockMvc → AssertJ integration*) cómo comprobar
  un campo JSON con `bodyJson()` y `extractingPath("$.status")`.
- Ejecuta `.\mvnw.cmd test -Dtest=HealthControllerTest`: debe decir `Tests run: 2` para esa clase.
- Bonus: rómpelo a propósito y compara el mensaje de error con el de `MockMvc`. ¿Cuál se lee mejor?
- Commit sugerido: `test(health): add MockMvcTester variant`.

## 6. Preguntas de entrevista

**1. ¿Qué diferencia hay entre `@WebMvcTest` y `@SpringBootTest`?**
> `@WebMvcTest` es un *test slice*: carga solo la capa web (controladores, Jackson, `@ControllerAdvice`,
> filtros) y configura `MockMvc`. No carga servicios ni repositorios, que se sustituyen por mocks con
> `@MockitoBean`. Es rápido y aísla el controlador. `@SpringBootTest` arranca el contexto completo y se usa
> para tests de integración. Puede combinarse con `@AutoConfigureMockMvc` o con un servidor real en un puerto aleatorio.

**2. ¿Qué es `MockMvc` y por qué no levanta un servidor?**
> Es una herramienta de Spring Test que invoca el `DispatcherServlet` directamente con peticiones y
> respuestas simuladas en memoria. Ejercita el mismo camino que una petición real (mapeo de rutas,
> serialización JSON, manejo de errores) sin Tomcat ni red. Así los tests son rápidos y deterministas.

**3. ¿Qué es el patrón AAA y por qué conviene ver fallar un test?**
> Arrange-Act-Assert: preparar los datos, ejecutar la acción y comprobar el resultado. Da una estructura
> predecible y fácil de leer. Ver fallar el test al menos una vez (cambiando lo esperado o el código)
> demuestra que la aserción realmente detecta errores. Si no, podría ser un falso verde que siempre pasa.
