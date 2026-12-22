# ADR-0008: Autenticación con JWT firmado (HS256) y servidor de recursos de Spring Security

- **Estado:** Aceptado
- **Fecha:** 2026-12-22

## Contexto
La API necesita saber quién hace cada petición. Restricciones: presupuesto cero, backend en Render Free (se duerme
tras ~15 min y la memoria se pierde al reiniciar), frontend Angular en otro dominio (Netlify) y un solo autor que
no puede dedicar semanas a la seguridad. La seguridad casera es donde más fallos aparecen, así que conviene
escribir lo mínimo y apoyarse en código mantenido.

## Decisión
- Login con email y contraseña (`POST /api/auth/login`) que devuelve un **JWT de acceso** firmado con **HS256**.
- Validación con el **OAuth2 Resource Server** de Spring Security (`NimbusJwtDecoder`) y emisión con
  `NimbusJwtEncoder`: no se escribe ningún filtro JWT a mano ni se añade una librería de terceros.
- Cadena de filtros **stateless**: sin sesión, sin cookies, sin CSRF. El token viaja en `Authorization: Bearer`.
- Claims: `sub` = id del usuario, `email`, `iat` y `exp`. Caducidad: **2 horas**.
- El secreto sale de la variable de entorno `JWT_SECRET` (mínimo 32 bytes); sin ella la app **no arranca**.
- Mismo mensaje y mismo coste de CPU (hash BCrypt falso) cuando el email no existe, para no revelar qué cuentas hay.

## Alternativas consideradas
- **Sesiones con cookie (`JSESSIONID`):** necesitan memoria o una tabla de sesiones, que se pierden cuando Render
  duerme el servicio, y obligan a defender CSRF y cookies entre dominios.
- **Librería externa (`jjwt`, `java-jwt`) con filtro propio:** más código propio que mantener y más riesgo de
  errores sutiles (algoritmo `none`, comparación de firmas) que Spring ya resuelve.
- **Proveedor externo (Cognito, Auth0, Keycloak, Supabase Auth):** menos código, pero añade dependencia, límites
  de la capa gratuita y oculta justo lo que quiero aprender. Se puede reconsiderar en v2 (vocabulario Cloud
  Practitioner: Amazon Cognito).
- **RS256 (clave pública y privada):** solo aporta si varios servicios verifican tokens sin poder firmarlos. Hoy
  hay un único servicio; si el servidor MCP (v2) lo necesita se migra.

## Consecuencias
- ✅ Nada que guardar en el servidor: encaja con Render Free y con escalar a cero.
- ✅ Poco código propio de seguridad: `SecurityConfig`, `JwtConfig` y `TokenService`.
- ⚠️ Un token **no se puede revocar** hasta que caduca: tras borrar una cuenta (tarea 1.7) o cambiar la
  contraseña, el token antiguo sigue valiendo hasta 2 h. `/api/auth/me` lee del token, no de la base de datos.
- ⚠️ No hay *refresh token*: cada 2 h hay que volver a iniciar sesión. Se revisa antes de v1 si molesta.
- ⚠️ Rotar `JWT_SECRET` invalida todos los tokens vigentes; hay que usar valores distintos en local y en Render.
- ⚠️ Dónde guardar el token en Angular (memoria o `localStorage`) se decide en la 0.2.8; `localStorage` queda
  expuesto si hay XSS.
- ⚠️ Sin límite de intentos de login todavía (fuerza bruta): tarea 1.1.
