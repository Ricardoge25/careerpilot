# 14 — Registro de usuarios con validación y BCrypt (tarea 0.2.4)

Rama: `feat/auth-register`. Endpoint nuevo: `POST /api/auth/register`.

## 1. Qué hace cada archivo

| Archivo | Para qué sirve |
|---|---|
| `pom.xml` | Añade `spring-boot-starter-validation` y `spring-security-crypto`. |
| `auth/AuthController.java` | Capa HTTP: recibe la petición y responde `201`. |
| `auth/AuthService.java` | Reglas: email único, hash de la contraseña y guardado. |
| `auth/RegisterRequest.java` / `RegisterResponse.java` | DTO de entrada (con validaciones) y de salida. |
| `auth/PasswordConfig.java` | Publica el `PasswordEncoder` BCrypt. |
| `auth/EmailAlreadyRegisteredException.java` | El error de negocio "email repetido". |
| `common/web/ConflictException.java` | Base de los errores `409`. |
| `common/web/ApiExceptionHandler.java` | Convierte excepciones en `ProblemDetail`. |
| `auth/User.java`, `UserRepository.java` | `normalizeEmail` y `existsByEmail`. |
| `auth/AuthRegistrationTest.java` | Cuatro casos: `201`, `409` y dos `400`. |

Se usa solo `spring-security-crypto` porque Spring Security completo bloquea todos los endpoints al añadirlo;
eso se configura en la 0.2.5.

## 2. Flujo de una petición

Todavía no hay pantalla en Angular (0.2.7); el cliente es `Invoke-RestMethod` o un test.

1. Llega `POST /api/auth/register` con JSON.
2. Spring convierte el JSON en `RegisterRequest` y, por `@Valid`, comprueba las reglas. Si fallan → `400`.
3. `AuthController` llama a `AuthService`.
4. El service normaliza el email y pregunta `existsByEmail`. Si existe → `409`.
5. Calcula el hash BCrypt y llama a `saveAndFlush`; Hibernate envía el `INSERT` a PostgreSQL.
6. Responde `201` con `id` y `email`. La contraseña y el hash no salen nunca.

## 3. Conceptos

- **Hash, sal y coste:** `$2a$10$…` indica versión, factor de coste (2¹⁰ rondas) y, a continuación, sal y hash.
  Se verifica con `matches`, nunca se descifra.
- **Límite de BCrypt:** 72 **bytes**. Se valida con `@AssertTrue` porque `@Size` cuenta caracteres.
- **DTO como `record`:** controla qué entra y qué sale; la entidad no se expone.
- **Capas:** controller (HTTP) → service (negocio) → repository (datos).
- **Inyección de dependencias:** las clases reciben sus colaboradores por el constructor.
- **`ProblemDetail` (RFC 9457):** `title`, `status`, `detail`, `instance` y propiedades extra como `errors`.
- **Condición de carrera:** dos registros simultáneos pueden pasar el `existsByEmail`; la restricción
  `UNIQUE` detiene al segundo y se traduce a `409`.
- **TDD:** primero los tests en rojo (`404`), después el código hasta verde.
- *Examen Cloud Practitioner:* para no gestionar contraseñas propias, AWS ofrece **Amazon Cognito**.

## 4. Errores reales

| Síntoma | Causa | Arreglo |
|---|---|---|
| `dependencies.dependency.version … is missing` | `org.springframork`: el BOM no reconoce un nombre mal escrito. | Revisar `groupId`. |
| IntelliJ: `Dependency … not found` | La librería aún no estaba descargada. | Ejecutar Maven y recargar el proyecto. |

## 5. Probarlo a mano

```powershell
$body = @{ email = "prueba@example.com"; password = "clave-de-prueba-123" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register -ContentType "application/json" -Body $body
```

## 6. Pendiente de seguridad

El endpoint es público y no tiene límite de peticiones: cualquiera puede crear cuentas. Se revisa en la
tarea 1.1.

## 7. Mini reto (opcional, 15-30 min)

El `400` por un JSON mal formado responde en inglés (`Failed to read request`). Haz que responda en español.
Pistas: sobrescribe `handleHttpMessageNotReadable` en `ApiExceptionHandler`, siguiendo el método que ya
sobrescribimos, y añade un test.

## 8. Preguntas de entrevista

**1. ¿Por qué BCrypt y no SHA-256?**
SHA-256 es rápido, así que un atacante puede probar miles de millones de contraseñas. BCrypt es lento a
propósito, con coste ajustable, y usa una sal distinta por contraseña.

**2. ¿Por qué comprobar el email si ya hay una restricción `UNIQUE`?**
La comprobación permite un mensaje claro; la restricción garantiza la integridad aunque dos peticiones lleguen
a la vez.

**3. ¿Por qué no devolver la entidad directamente?**
Expondría campos internos como el hash, ataría la API al esquema y permitiría que el cliente intentara fijar
campos que no le corresponden.
