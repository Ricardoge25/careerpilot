# 15 — Login con JWT y seguridad stateless (tarea 0.2.5)

Rama: `feat/auth-login`. Endpoints nuevos: `POST /api/auth/login` y `GET /api/auth/me` (protegido).
Decisión de fondo: [ADR-0008](../adr/0008-autenticacion-jwt-stateless.md).

## 1. Qué hace cada archivo

| Archivo | Para qué sirve |
|---|---|
| `pom.xml` | Cambia `spring-security-crypto` por `spring-boot-starter-security-oauth2-resource-server` (trae Spring Security, JWT y BCrypt) y añade `spring-boot-starter-security-test`. |
| `application.yaml` | Bloque `app.jwt`: `secret` (de `JWT_SECRET`, sin valor por defecto) y `expiration: 2h`. |
| `auth/JwtProperties.java` | Lee `app.jwt` y comprueba al arrancar que el secreto tiene 32 bytes o más. |
| `auth/JwtConfig.java` | Crea `JwtEncoder` (firma) y `JwtDecoder` (verifica) con la misma clave HS256. |
| `auth/SecurityConfig.java` | La cadena de filtros: stateless, rutas públicas, todo lo demás exige token. |
| `auth/TokenService.java` | Arma las claims (`sub`, `email`, `iat`, `exp`) y firma el token. |
| `auth/LoginRequest.java`, `LoginResponse.java`, `MeResponse.java` | DTO de entrada y de salida. |
| `auth/InvalidCredentialsException.java` | "Email o contraseña incorrectos" (401). |
| `common/web/UnauthorizedException.java` | Base de los errores 401, como `ConflictException` lo es de los 409. |
| `common/web/ApiExceptionHandler.java` | Nuevo método que convierte `UnauthorizedException` en `ProblemDetail` 401. |
| `auth/AuthService.java` / `AuthController.java` | `login` y `/me`. |
| `src/test/resources/config/application.yaml` | Secreto falso solo para tests. |
| `AuthLoginTest.java` | 8 casos: login correcto, clave mala, email inexistente, campos vacíos, `/me` sin token, token alterado, token válido y `health` público. |
| `HealthControllerTest`, `VersionControllerTest`, `CorsConfigTest` | Ahora importan `SecurityConfig` y `JwtConfig`. |

## 2. Flujo de un request

**Login** (`POST /api/auth/login`):

1. Angular (todavía no existe; hoy es `Invoke-RestMethod`) envía el JSON con email y contraseña.
2. La cadena de filtros ve que la ruta es pública y lo deja pasar.
3. `@Valid` comprueba que no haya campos vacíos; si fallan, `400`.
4. `AuthService` normaliza el email y busca al usuario en PostgreSQL.
5. Compara la contraseña con el hash BCrypt. Si el email no existe, compara contra un hash falso para tardar lo mismo.
6. Si algo no cuadra, `401` con un único mensaje. Si cuadra, `TokenService` firma el JWT.
7. Responde `{accessToken, tokenType: "Bearer", expiresIn: 7200}`.

**Petición protegida** (`GET /api/auth/me`):

1. El cliente envía `Authorization: Bearer <token>`.
2. El filtro del *resource server* extrae el token, comprueba la **firma** y la **caducidad** con el `JwtDecoder`.
3. Si algo falla, responde `401` y **el controlador ni se ejecuta**.
4. Si es válido, guarda el token ya verificado como usuario actual; `@AuthenticationPrincipal Jwt` lo entrega al método.
5. `/me` responde con `id` y `email` leídos de las claims. No toca la base de datos.

## 3. Conceptos

- **Autenticación vs. autorización:** la primera responde "¿quién eres?" (login); la segunda, "¿qué puedes hacer?" (reglas por ruta).
- **401 vs. 403:** `401` = no sé quién eres (sin token o inválido); `403` = sé quién eres pero no tienes permiso.
- **JWT:** tres partes en Base64 separadas por puntos: `cabecera.datos.firma`. Los datos **no van cifrados**,
  solo firmados: cualquiera puede leerlos, nadie puede modificarlos sin que la firma falle. Por eso no se
  guardan secretos dentro.
- **HS256:** firma simétrica (HMAC con SHA-256). La misma clave firma y verifica; quien la tenga puede falsificar
  tokens. Por eso `JWT_SECRET` vive en variables de entorno y nunca en git.
- **Stateless:** el servidor no recuerda nada entre peticiones; el token trae todo lo necesario. Encaja con Render
  Free, que se duerme y pierde la memoria.
- **CSRF:** ataque que aprovecha que el navegador envía cookies solo. Sin cookies de sesión, no hay nada que defender.
- **Cadena de filtros (`SecurityFilterChain`):** cada petición pasa por una fila de filtros antes del controlador.
  Las reglas de `authorizeHttpRequests` se evalúan en orden y **gana la primera que coincide**.
- **Claims `sub`, `iat`, `exp`:** quién, cuándo se emitió y cuándo caduca (nombres estándar del RFC 7519).
- **`@ConfigurationProperties`:** enlaza un bloque del YAML con un `record` tipado y permite fallar al arrancar.
- **Ataque de tiempo (*timing attack*) y enumeración de usuarios:** si un email inexistente respondiera más
  rápido (porque se salta BCrypt), medir tiempos revelaría qué cuentas existen. Se evita haciendo el mismo trabajo.
- **Tests de capa web (`@WebMvcTest`):** cargan solo controladores, así que la seguridad real hay que importarla
  con `@Import`. Sin eso, Spring aplica su seguridad por defecto (todo cerrado).
- *Examen Cloud Practitioner:* el secreto en producción se guardaría en **AWS Secrets Manager** o **Systems
  Manager Parameter Store**; **Amazon Cognito** reemplazaría todo este módulo.

## 4. Errores reales

| Síntoma | Causa | Arreglo |
|---|---|---|
| Los 8 tests fallan con `Could not find a valid Docker environment` | Docker Desktop apagado: el rojo no probaba nada. | Abrir Docker, repetir y comprobar que falla por `404`. |
| `VersionControllerTest` → `401` con `WWW-Authenticate: Basic` | Un `@WebMvcTest` olvidado seguía con la seguridad por defecto. | `@Import({SecurityConfig.class, JwtConfig.class})`. |
| 4 errores de compilación a la vez (`getMessage()`, `super(message)`, `throw`) | `UnauthorizedException` sin `extends RuntimeException`. | Añadir `extends RuntimeException`. Un error de origen puede producir varios mensajes. |
| `PathNotFound ... found '[B'` | `JsonPath.read` recibió `byte[]` en lugar de `String`. | Convertir los bytes a `String` (UTF-8) antes. |

## 5. Probarlo a mano

```powershell
$body = @{ email = "ana@example.com"; password = "secret-password" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register -ContentType "application/json" -Body $body
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json" -Body $body; $login
curl.exe -i http://localhost:8080/api/auth/me
Invoke-RestMethod -Uri http://localhost:8080/api/auth/me -Headers @{ Authorization = "Bearer $($login.accessToken)" }
```

Resultado esperado: `201`, un token con `expiresIn = 7200`, `401` sin token y `id` + `email` con token.

## 6. Pendiente de seguridad

- Sin límite de intentos de login ni de registro (fuerza bruta): tarea 1.1.
- El token no se revoca antes de caducar (ver ADR-0008): afecta a "Eliminar mi cuenta" (1.7).
- La respuesta `401` del resource server no lleva cuerpo `ProblemDetail`, solo la cabecera `WWW-Authenticate`.
- Rotar `JWT_SECRET` cierra todas las sesiones.

## 7. Mini reto (opcional, 15-30 min)

Nada garantiza hoy que la regla "el secreto debe tener 32 bytes" siga funcionando: ningún test la cubre y, si
alguien la quita, la app arrancaría con una clave débil. Escribe `JwtPropertiesTest` (sin Spring, en
`src/test/java/com/careerpilot/auth/`) con tres casos: secreto de 31 bytes → `IllegalArgumentException`; secreto de
32 bytes → se crea; secreto `null` → `IllegalArgumentException`. Pistas: `assertThatThrownBy(() -> new JwtProperties(...))`
y `Duration.ofHours(2)` para el segundo parámetro. Es un test de 20 líneas y se integra en `main`.

## 8. Preguntas de entrevista

**1. ¿Qué diferencia hay entre una sesión con cookie y un JWT?**
La sesión guarda el estado en el servidor y el cliente solo lleva un identificador; el JWT lleva los datos firmados
y el servidor solo verifica. El JWT escala sin almacén compartido, pero no se puede revocar antes de que caduque
sin añadir una lista negra.

**2. ¿Por qué el login devuelve el mismo error si el email no existe o si la contraseña es incorrecta?**
Para evitar la enumeración de usuarios. Además se ejecuta BCrypt contra un hash falso para que los tiempos de
respuesta sean parecidos y no se pueda distinguir midiendo.

**3. ¿Es seguro guardar el email dentro del JWT? ¿Y una contraseña?**
El email es admisible porque el token va firmado pero no cifrado: lo puede leer quien lo tenga, y es el propio
usuario. Una contraseña o cualquier secreto, nunca.
