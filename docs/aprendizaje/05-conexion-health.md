# 05 — Angular habla con Spring: `/api/health` y CORS (tarea 0.1.8)

Primera conexión de punta a punta: la página pregunta al backend si está vivo y muestra **comprobando**,
**Servidor: OK** o un error. Rama: `feat/health-connection`.

## 1. Archivos y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `backend/.../common/web/CorsConfig.java` | Autoriza a los orígenes permitidos a leer `/api/**`. |
| `backend/.../common/web/CorsConfigTest.java` | Comprueba que el frontend está autorizado y un origen desconocido recibe `403`. |
| `backend/src/main/resources/application.yaml` | Propiedad `app.cors.allowed-origins`, sobreescribible con `CORS_ALLOWED_ORIGINS`. |
| `frontend/src/environments/environment.ts` | Configuración de producción. `apiUrl` se completa en la 0.1.11. |
| `frontend/src/environments/environment.development.ts` | Configuración local: reemplaza a la anterior con `npm start`. |
| `frontend/angular.json` | Regla `fileReplacements` que hace ese reemplazo. |
| `frontend/src/app/app.config.ts` | Registra `provideHttpClient()`. |
| `frontend/src/app/core/health/health.service.ts` | Pide el estado del servidor. |
| `frontend/src/app/core/health/health.service.spec.ts` | Test del servicio con una red falsa. |
| `frontend/src/app/app.ts` / `app.html` / `app.spec.ts` | Muestran y prueban los tres estados. |

## 2. Flujo completo de un request

1. El navegador carga la app desde `http://localhost:4200`.
2. Angular crea `App`. El signal `serverStatus` empieza en `'checking'`.
3. El constructor llama a `healthService.getHealth().subscribe(...)`: **ahí** sale la petición.
4. El navegador envía `GET http://localhost:8080/api/health` con la cabecera `Origin: http://localhost:4200`.
5. En Spring, el `DispatcherServlet` aplica la regla de `CorsConfig`. Si el origen no está permitido, responde
   `403` sin llegar al controlador.
6. `HealthController.health()` devuelve el `record` y Jackson lo convierte en `{"status":"UP"}`.
7. La respuesta lleva `Access-Control-Allow-Origin: http://localhost:4200`; el navegador deja que la app la lea.
8. Se ejecuta `next`, `serverStatus` pasa a `'ok'` y `@switch` repinta solo ese párrafo.

Si el backend está apagado, se ejecuta `error` y el estado pasa a `'error'`. Todavía no hay base de datos.

## 3. Conceptos

### Origen y CORS
Un **origen** es protocolo + dominio + puerto. `localhost:4200` y `localhost:8080` son distintos. Por la
*same-origin policy*, el navegador no deja que una página lea respuestas de otro origen salvo que el servidor
lo autorice con cabeceras **CORS**. Para peticiones "no simples" (por ejemplo, con `Authorization` o un `POST`
con JSON), el navegador manda antes un **preflight** (`OPTIONS`) pidiendo permiso.

CORS protege a la persona usuaria en el navegador. **No es autenticación:** `curl` ignora estas reglas.

### Alternativa: proxy de desarrollo (no la usamos)
`ng serve` puede reenviar `/api` al backend con un `proxy.conf.json`; el navegador ve un solo origen. Solo
funciona en desarrollo, y en producción (Netlify → Render) necesitamos CORS de todas formas.

### Configuración externa
`${CORS_ALLOWED_ORIGINS:http://localhost:4200}` es "variable de entorno o valor por defecto". El mismo `.jar`
sirve en tu equipo y en Render.
*Examen Cloud Practitioner:* en AWS esta configuración iría en variables de entorno del servicio, y los
secretos en **AWS Secrets Manager** o **Systems Manager Parameter Store**.

### Servicios e inyección de dependencias
| Angular | Spring |
|---|---|
| `@Injectable({ providedIn: 'root' })` | `@Service` (una sola instancia) |
| `inject(HttpClient)` | Inyección por constructor |
| `providers` en `app.config.ts` | Beans de configuración |
| `interface Health` | `record HealthResponse` |

### Observable vs signal
- Un **Observable** describe algo que llegará después. El de `HttpClient` es perezoso: sin `subscribe`, no hay
  petición. Emite una respuesta y termina.
- Un **signal** guarda el valor actual que la vista lee.

Aquí el Observable trae el dato y el signal lo guarda para pintarlo.

### Tipos unión
`type ServerStatus = 'checking' | 'ok' | 'error'` solo permite esos tres textos; si escribes `'okey'`,
TypeScript no compila.

### Probar HTTP sin red
`provideHttpClientTesting()` sustituye la red. `expectOne` captura la petición, y `flush` o `error` la
responden. En una app zoneless, `whenStable()` espera a las peticiones pendientes: **primero responde, luego
espera**.

## 4. Comandos usados

| Comando | Qué hace |
|---|---|
| `npx ng generate environments` | Crea los archivos de entorno y la regla de reemplazo. |
| `.\mvnw.cmd test` | Tests del backend (5). |
| `npm test -- --watch=false` | Tests del frontend (4). |
| `.\mvnw.cmd spring-boot:run` | Levanta la API en el puerto 8080. |
| `npm start` | Levanta el frontend en el puerto 4200. |

Git:
- [x] `git pull` y `git switch -c feat/health-connection`.
- [ ] `git add backend frontend` y `git status --short`.
- [ ] `git commit`, `git push -u origin feat/health-connection`, `gh pr create`.

## 5. Mini reto (15-30 min): botón "Comprobar de nuevo"

Si el servidor falla, hoy hay que recargar la página. El estado de error de DESIGN.md incluye un botón para
reintentar, y lo usaremos al desplegar (0.1.11).

Pistas:
- Mueve el `subscribe` del constructor a un método `checkServer()` y llámalo desde el constructor.
- Al empezar, `checkServer()` vuelve a poner el estado en `'checking'`.
- En `app.html`, muestra el botón solo en el caso `'error'`:
  `<button matButton="outlined" type="button" (click)="checkServer()">Comprobar de nuevo</button>`.
- Pon el botón **fuera** del párrafo con `role="status"` (un bloque `@if` aparte).
- Como la plantilla lo usa, el método no puede ser `private`; usa `protected`.
- Test: responde la primera petición con `error`, haz clic (`button.click()`), captura la segunda con
  `expectOne` y respóndela con `{ status: 'UP' }`. Para encontrar el botón, busca entre
  `page.querySelectorAll('button')` el que contenga ese texto.
- Commit sugerido: `feat(ui): add retry button to server status`.

## 6. Preguntas de entrevista

**1. ¿Qué es CORS y por qué `curl` funciona cuando el navegador bloquea la petición?**
> Es un mecanismo con el que un servidor autoriza, mediante cabeceras, a páginas de otros orígenes a leer sus
> respuestas. Lo hace cumplir el navegador para proteger a quien navega. `curl` no es un navegador y no aplica
> la *same-origin policy*, por eso CORS no sustituye a la autenticación.

**2. ¿Qué diferencia hay entre un Observable y un signal en Angular?**
> Un Observable representa valores que llegan en el tiempo y no hace nada hasta que se suscribe alguien; se
> usa para HTTP y flujos de eventos. Un signal tiene siempre un valor actual, se lee de forma síncrona y avisa
> a la vista cuando cambia; se usa para el estado.

**3. ¿Cómo pruebas un servicio que usa `HttpClient`?**
> Con `provideHttpClientTesting()` y `HttpTestingController`: se llama al método, se espera exactamente una
> petición a la URL, se comprueba el verbo, se responde con datos o errores simulados y se verifica que no
> queden peticiones. Es rápido y no depende del backend.
