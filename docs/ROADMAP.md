# ROADMAP — CareerPilot

Ritmo previsto: **~10 h/semana**. Cada tarea dura **1-3 h** y tiene un criterio de *Hecho cuando* verificable
y el concepto principal que se aprende. Los mini retos de los apuntes son trozos reales de la tarea actual o
siguiente (no ejercicios aislados). Leyenda: ✅ hecho · 🔄 en curso · ⬜ pendiente.

| Hito | Objetivo | Semanas | Fecha objetivo | Pronóstico (ritmo reciente) | Pronóstico (ritmo medio) | Estado |
|---|---|---|---|---|---|---|
| v0.1 | Cimientos + "hola mundo" desplegado de punta a punta | 1-2 | 2026-12-10 | **2026-12-06 (real)** | — | 🟢 4 días antes |
| v0.2 | Base de datos + registro/login JWT | 3-5 | 2026-12-31 | 2026-12-30 | 2026-12-26 | 🟡 a tiempo (−1 día) |
| v0.3 | Tracker Kanban de postulaciones | 6-8 | 2027-01-21 | 2027-01-19 | 2027-01-05 | 🟡 a tiempo (−2 días) |
| v0.4 | CV en PDF → texto → fragmentos + embeddings | 9-10 | 2027-02-04 | 2027-02-03 | 2027-01-13 | 🟡 a tiempo (−1 día) |
| v0.5 | Análisis de vacante + match semántico explicado | 11-13 | 2027-02-25 | 2027-03-04 | 2027-01-27 | 🟡 límite (+7 días) |
| v1 | MVP publicable (pulido, seguridad, privacidad y aspectos legales, demo) | 14-17 | 2027-03-25 | 2027-03-31 | 2027-02-10 | 🟡 límite (+6 días) |
| v2 | IA avanzada, observabilidad, MCP, AWS | 16+ | — | — | — | Después del v1 |

### Calendario y ritmo (actualizado el 2026-12-22, sesión 19)

**Cómo se calcula** (para poder repetirlo al cerrar cada sesión):

- **Semana 1 empezó el 2026-11-27** (primer commit). La *fecha objetivo* es el último día de la última semana
  estimada del hito (semana *n* termina el día 7*n* − 1 desde esa fecha).
- **Horas de plan** = suma de la columna *h* de las tareas hechas (en rangos, el punto medio). Hasta el v1 hay
  **107,5 h** de plan; llevamos **36 h** (v0.1 completa y 0.2.1-0.2.5 y 0.2.9); quedan **71,5 h**.
- **Ritmo medio** = horas de plan hechas ÷ semanas desde el inicio = 36 ÷ 3,6 = **10,1 h/semana**.
- **Ritmo reciente** = horas de plan hechas desde el cierre de v0.1 (2026-12-06) ÷ semanas transcurridas =
  11,5 ÷ 2,3 = **5,0 h/semana**. Es el que manda para el *Estado*, porque es el más prudente.
- **Pronóstico** = hoy + horas de plan que faltan para cerrar el hito ÷ ritmo.
- **Semáforo** sobre el ritmo reciente: 🟢 pronóstico 7 días o más **antes** del objetivo · 🟡 dentro de ±7 días ·
  🔴 más de 7 días **después**.

**Lectura de hoy:** el ritmo medio engaña, porque las dos primeras semanas fueron rápidas (24,5 h de plan en
10 días). Desde entonces el avance ha sido de unas 5 h de plan por semana; la sesión 18 fue solo de dudas y la
0.2.5 tardó 13 días naturales en cerrarse. Con ese ritmo todos los hitos quedan en 🟡, pero **sin colchón**: el
v0.5 y el v1 salen al límite (+7 y +6 días), y cualquier semana floja los pasa a 🔴. Si se recupera el ritmo
previsto (~10 h/semana), el v1 se adelanta más de un mes.

**Qué hacer según el semáforo:**

- **🔴 Atrasado → recortar o posponer.** Candidatas ya identificadas: 0.2.6 (Swagger, 1 h; pasa a v1) y reducir
  los apuntes de tareas pequeñas. No se recortan seguridad, tests del backend ni las tareas legales previas a difundir.
- **🟢 Adelantado → adelantar tareas independientes.** Candidatas: **1.11** (la revisión legal tiene tiempos de
  espera: conviene pedir la cita con semanas de margen), 1.10 (búsqueda de marca, 1 h) y 1.8 (`SECURITY.md`,
  Dependabot y CodeQL, 1-2 h).

**Historial de ritmo** (una fila al cerrar cada sesión con avance):

| Fecha | Horas de plan acumuladas | Qué cerró |
|---|---|---|
| 2026-12-06 | 24,5 | v0.1 completa (sesión 13) |
| 2026-12-08 | 29,5 | 0.2.1, 0.2.2 y 0.2.3 (sesiones 14-15) |
| 2026-12-09 | 31,5 | 0.2.4 (sesión 17) |
| 2026-12-22 | 34,5 | 0.2.5 (sesión 19) |
| 2026-12-22 | 36,0 | 0.2.9: registro, login y `/me` verificados en producción (sesión 19) |

---

## v0.1 — Cimientos y "hola mundo" desplegado (semanas 1-2)

**Meta de la semana 1:** una página en Netlify que llama a `/api/health` en Render y muestra "OK".

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 0.1.1 ✅ | Sesión 1: alcance, estructura, CLAUDE.md, ROADMAP, ARCHITECTURE, ADRs, guía de instalación | 2 | Los documentos existen en `docs/` | Monorepo, ADR, planificación |
| 0.1.2 ✅ | Instalar herramientas (ver SETUP-WINDOWS) | 2 | Todos los comandos de verificación muestran la versión esperada | Toolchain Java/Node/Docker |
| 0.1.3 ✅ | `git init`, primer commit y repo público en GitHub con `gh` | 1 | El repo se ve en github.com con los docs | Git: init, add, commit, remote, push |
| 0.1.4 ✅ | Generar backend con Spring Initializr (Web, Actuator) + endpoint `GET /api/health` | 2 | `mvnw spring-boot:run` y `curl localhost:8080/api/health` → `{"status":"UP"}` | Spring Boot, `@RestController`, Maven wrapper |
| 0.1.5 ✅ | Primer test con JUnit 5 + `@WebMvcTest` del endpoint | 1 | `mvnw test` → `BUILD SUCCESS`, 1 test verde | JUnit 5, MockMvc, AAA (Arrange-Act-Assert) |
| 0.1.6 ✅ | Sistema de diseño antes del frontend: 3 direcciones visuales, maquetas privadas de v1, `docs/design/DESIGN.md` (tokens → tema M3 + Tailwind), ADR-0007 | 3 | `docs/design/DESIGN.md` en el repo; maquetas revisadas (solo en local); dirección elegida | Design tokens, theming de Material 3, `@theme` de Tailwind v4, contraste WCAG |
| 0.1.7 ✅ | Generar frontend con `npx @angular/cli@22` (standalone, zoneless, strict) + `.nvmrc` (24) + Tailwind + Material con el tema de `docs/design/DESIGN.md` §5-6 | 2 | `npm start` muestra la página en `localhost:4200` | Angular CLI, componentes standalone |
| 0.1.8 ✅ | Servicio Angular que llama `/api/health` con `HttpClient` y muestra el estado con signals; CORS en backend | 2 | La página muestra "Servidor: OK" en local | `HttpClient`, signals, CORS, proxy de dev |
| 0.1.9 ✅ | Dockerfile multi-stage del backend con JVM ajustada a 512 MB | 2 | `docker run -m 512m` arranca y responde `/api/health` | Docker, capas, `MaxRAMPercentage` |
| 0.1.10 ✅ | Desplegar backend en Render Free (Docker) | 1-2 | `https://<app>.onrender.com/api/health` responde | PaaS, variables de entorno, cold start |
| 0.1.11 ✅ | Desplegar frontend en Netlify con `environment.ts` (producción) apuntando a Render + aviso "despertando servidor" | 2 | La URL de Netlify muestra OK (tras el aviso si estaba dormido) | Builds de producción, environments, UX de cold start |
| 0.1.12 ✅ | CI en GitHub Actions: build + test de backend y frontend en cada PR | 2 | Un PR muestra los checks en verde | CI, workflows YAML, cachés |
| 0.1.13 ✅ | CD: publicar imagen en GHCR y disparar deploy de Render (deploy hook) al mergear a `main` | 2 | Merge a `main` → nueva versión desplegada sola | CD, registry de contenedores, secrets de GitHub |

## v0.2 — Base de datos y autenticación (semanas 3-5)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 0.2.1 ✅ | `infra/docker/docker-compose.yml` con PostgreSQL + pgvector | 1 | `docker compose up -d` y `psql` muestra `CREATE EXTENSION vector` OK | Docker Compose, volúmenes, puertos |
| 0.2.2 ✅ | Conectar Spring Data JPA + Flyway; migración `V1__create_users.sql` | 2 | Al arrancar, Flyway aplica V1 y la tabla existe | ORM, entidades, migraciones versionadas |
| 0.2.3 ✅ | Test de integración con Testcontainers del repositorio de usuarios | 2 | `mvnw verify` levanta un Postgres temporal y pasa | Testcontainers, `@DataJpaTest` |
| 0.2.4 ✅ | `POST /api/auth/register` con validación y BCrypt | 2 | Registrar dos veces el mismo email → 409 con `ProblemDetail` | DTO `record`, Jakarta Validation, hashing |
| 0.2.5 ✅ | `POST /api/auth/login` que emite JWT; filtro de seguridad stateless | 3 | Endpoint protegido: 401 sin token, 200 con token | Spring Security, JWT, filtros |
| 0.2.6 ⬜ | springdoc-openapi con esquema Bearer | 1 | Swagger UI en `/swagger-ui.html` permite autorizar y probar | OpenAPI, documentación de APIs |
| 0.2.7 ⬜ | Angular: páginas de registro/login con Reactive Forms + Material | 3 | Puedo registrarme e iniciar sesión desde la UI | Reactive Forms, validadores, routing |
| 0.2.8 ⬜ | Angular: `AuthService` con signals, interceptor JWT, `authGuard` | 2 | Rutas privadas redirigen a login; el token viaja en cada request | Interceptores funcionales, guards |
| 0.2.9 ✅ | Producción: base en Neon Free + variables en Render | 1-2 | Registro/login funcionan en la URL pública | Gestión de secretos, connection strings |

## v0.3 — Tracker Kanban (semanas 6-8)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 0.3.1 ⬜ | Migración + entidad `JobApplication` (empresa, cargo, URL, estado enum, fechas, notas) ligada al usuario | 2 | Tabla creada; test de repositorio verde | Relaciones JPA, enums, auditoría de fechas |
| 0.3.2 ⬜ | CRUD REST `/api/applications` (solo datos del usuario autenticado) | 3 | Tests: un usuario no puede ver/editar los de otro (403/404) | Autorización por propietario, paginación |
| 0.3.3 ⬜ | `PATCH /api/applications/{id}/status` con historial de cambios | 2 | Cambiar estado guarda fecha del cambio | Diseño de endpoints, eventos de dominio simples |
| 0.3.4 ⬜ | Angular: tablero Kanban de 5 columnas con CDK Drag & Drop | 3 | Arrastrar una tarjeta cambia su estado en la BD | Angular CDK, `computed()` para agrupar |
| 0.3.5 ⬜ | Diálogo de crear/editar con notas y fechas (Material Dialog + Datepicker) | 2 | Crear, editar y borrar desde la UI | Material Dialog, formularios con fechas |
| 0.3.6 ⬜ | Actualización optimista + manejo de errores con snackbar | 2 | Si el backend falla, la tarjeta vuelve a su columna y aparece aviso | UX optimista, rollback de estado |

## v0.4 — CV → texto → fragmentos + embeddings (semanas 9-10)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 0.4.1 ⬜ | Añadir Spring AI 2.0 + Ollama; perfil `dev` con `nomic-embed-text` | 2 | Test manual: generar un embedding y ver su dimensión (768) | Spring AI, `EmbeddingModel`, qué es un embedding |
| 0.4.2 ⬜ | `POST /api/cv` (multipart, máx. 2 MB, solo PDF) → extraer texto con el lector PDF de Spring AI | 2 | Subir un PDF devuelve el número de páginas y caracteres | Multipart, validación de archivos, PDF parsing |
| 0.4.3 ⬜ | Chunking del texto (por tokens con solapamiento) | 2 | Test unitario: un texto largo produce N fragmentos con solape | Chunking, `TokenTextSplitter` |
| 0.4.4 ⬜ | Guardar fragmentos en `PgVectorStore` con metadatos del usuario; el PDF no se guarda (ADR-0004) | 2 | Tabla `vector_store` tiene filas del usuario | Vector store, pgvector, índice HNSW |
| 0.4.5 ⬜ | Búsqueda semántica de prueba `GET /api/cv/search?q=` filtrando por usuario | 1 | Buscar "Angular" devuelve los fragmentos relevantes | Similaridad coseno, filtros de metadatos |
| 0.4.6 ⬜ | Angular: subida de CV con progreso y vista del texto extraído | 2 | Subo el CV desde la UI y veo el resumen | Upload con progreso, `HttpEvent` |

## v0.5 — Análisis de vacante y match semántico (semanas 11-13)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 0.5.1 ⬜ | Definir `JobRequirements` (record) y extractor con `ChatClient` + salida estructurada | 3 | Pegar una vacante devuelve JSON válido (skills, seniority, modalidad, salario) | Prompting, structured output, JSON Schema |
| 0.5.2 ⬜ | Prompts en español versionados en `resources/prompts/` + 5 vacantes de ejemplo | 2 | Los 5 ejemplos producen JSON que pasa validación | Ingeniería de prompts, few-shot |
| 0.5.3 ⬜ | Caché por hash SHA-256 del texto de la vacante | 1 | La segunda llamada idéntica no invoca al modelo (log lo confirma) | Caché, idempotencia, ahorro de cuota |
| 0.5.4 ⬜ | Match: por cada skill requerida, buscar evidencia en los fragmentos del CV (umbral de similitud) | 3 | Se obtiene lista de "cumplo / me falta" con fragmento de evidencia | RAG, retrieval, umbrales |
| 0.5.5 ⬜ | Score ponderado + explicación generada por el LLM ("qué destacar") | 2 | Respuesta incluye score 0-100 y 3 recomendaciones citando el CV | Scoring explicable, grounding |
| 0.5.6 ⬜ | Perfil `gemini`: Flash-Lite para extracción; reintentos con backoff ante 429; timeouts | 2 | Simulando 429, se reintenta y finalmente responde o da error claro | Resiliencia, Spring Retry, rate limits |
| 0.5.7 ⬜ | Cuota diaria de análisis por usuario (p. ej. 10/día) | 2 | El 11.º análisis del día responde 429 con mensaje en español | Rate limiting de negocio |
| 0.5.8 ⬜ | Angular: pantalla "Analizar vacante" con resultado visual y botón "Guardar en tracker" | 3 | Flujo completo desde la UI | Componentes de presentación, chips, progreso |
| 0.5.9 ⬜ | Anonimizar los datos personales del CV (nombre, correo, teléfono, dirección) antes de enviarlo a Gemini; verificar en los términos vigentes si la capa gratuita usa el contenido para entrenar o lo revisan personas; ADR | 3 | Test unitario: un texto con correo y teléfono sale con marcadores (`[EMAIL]`, `[PHONE]`); ningún log ni prompt enviado contiene esos datos | Minimización de datos, privacidad desde el diseño, expresiones regulares |

## v1 — MVP publicable (semanas 14-17)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 1.1 ⬜ | Revisión de seguridad (`/security-review`), CORS estricto, headers, límites de tamaño, límite de intentos en login y registro, prompt injection | 3 | Sin hallazgos críticos; el intento N+1 de login seguido responde 429 | OWASP Top 10 básico, fuerza bruta, prompt injection |
| 1.2 ⬜ | Manejo de errores y estados vacíos/cargando en toda la UI | 2 | Ninguna pantalla queda en blanco ante errores | UX de errores |
| 1.3 ⬜ | Cuenta demo con datos de ejemplo + botón "Probar demo" | 2 | Un reclutador entra sin registrarse | Seeds, perfiles |
| 1.6 ⬜ | Política de tratamiento de datos y términos de uso (páginas públicas) + casilla de aceptación obligatoria en el registro; guardar fecha y versión aceptada | 3 | No se puede registrar sin aceptar; la BD guarda versión y fecha | Habeas Data (Ley 1581 de 2012), consentimiento, transferencia internacional de datos |
| 1.7 ⬜ | "Eliminar mi cuenta": borrado completo (usuario, postulaciones, fragmentos y embeddings del CV) | 2 | Test de integración: tras borrar no queda ninguna fila del usuario | Derecho de supresión, transacciones, borrado en cascada |
| 1.8 ⬜ | `SECURITY.md` + Dependabot + CodeQL + escaneo de secretos con bloqueo en push | 1-2 | GitHub muestra las cuatro protecciones activas | Seguridad de la cadena de suministro |
| 1.9 ⬜ | Logs sin datos personales (CV, contraseñas, tokens) + `docs/INCIDENTES.md` (rotar secretos, avisar a usuarios y a la SIC) | 2 | Revisión de logs sin datos personales; plan escrito | Observabilidad segura, respuesta a incidentes |
| 1.10 ⬜ | Buscar "CareerPilot" en marcas (SIC) e internet | 1 | Resultado documentado; decidir si se mantiene el nombre | Propiedad intelectual básica |
| 1.11 ⬜ | Revisión legal (p. ej. consultorio jurídico universitario, gratuito) antes de difundir la app | — | Observaciones aplicadas | Cumplimiento normativo |
| 1.4 ⬜ | README con GIF, diagrama, badges de CI y enlace a la demo | 2 | README listo para portafolio | Comunicación técnica |
| 1.5 ⬜ | Etiqueta `v1.0.0` + release notes + post de LinkedIn | 1 | Release publicada en GitHub | SemVer, releases |

> Las tareas 1.6 a 1.11 (y la 0.5.9) van **antes** de la 1.5: no se difunde la app sin ellas.

## v2 — IA avanzada, observabilidad y cloud (semana 16+)

| # | Tarea | h | Hecho cuando | Aprendo |
|---|---|---|---|---|
| 2.1 ⬜ | Registro de tokens, costo estimado y latencia por request (tabla + advisor de Spring AI) | 3 | Cada llamada IA deja una fila con tokens y ms | Observabilidad de LLMs |
| 2.2 ⬜ | Dataset de evals (20-30 vacantes etiquetadas a mano) | 3 | `evals/dataset/*.json` con respuestas esperadas | Datasets de evaluación |
| 2.3 ⬜ | Métricas del extractor (precisión/recall de skills) y del match | 3 | Comando de evals imprime tabla de métricas | Evals, métricas de calidad |
| 2.4 ⬜ | Chat de preparación de entrevista con streaming SSE | 3 | Las respuestas aparecen token a token en Angular | SSE, `Flux`, streaming |
| 2.5 ⬜ | Memoria del chat por postulación | 2 | El chat recuerda la vacante y el CV | Chat memory |
| 2.6 ⬜ | Dashboard de brechas: skills más pedidas vs. las mías | 3 | Gráfico con top 10 skills faltantes | Agregaciones SQL, gráficos |
| 2.7 ⬜ | Servidor MCP que expone el tracker (listar/crear postulaciones) | 3 | Claude Desktop puede consultar mi tracker | MCP, `@McpTool` |
| 2.8 ⬜ | Terraform: backend remoto + AWS Budgets + red | 3 | `terraform plan` limpio; alerta de presupuesto creada | IaC, Budgets, VPC |
| 2.9 ⬜ | Terraform: S3 + CloudFront (front), ECR + ECS/EC2 (back), RDS, Secrets Manager, CloudWatch | 3×3 | Demo funcionando en AWS | Servicios AWS (vocabulario Cloud Practitioner) |
| 2.10 ⬜ | Ventana de despliegue AWS + `terraform destroy` documentado | 2 | Factura en 0 USD confirmada en Billing | Modelo de precios, gobernanza de costos |

---

## Registro de sesiones

| Fecha | Sesión | Qué se hizo | Siguiente paso |
|---|---|---|---|
| 2026-11-27 | 1 | Alcance definido; estructura de monorepo; CLAUDE.md, ROADMAP, ARCHITECTURE, SETUP-WINDOWS, ADR 0001-0004, apunte 00; plugins de Claude Code instalados | 0.1.2 instalar herramientas → 0.1.3 primer commit y repo en GitHub |
| 2026-11-29 | 2 | Herramientas instaladas y repo público en GitHub; backend generado con Initializr (Spring Boot 4.1.3, Java 21) y reubicado en `backend/`; `GET /api/health` creado por el autor; proyecto abierto en IntelliJ (Maven integrado, por incompatibilidad con el wrapper); ADR-0006; apunte 01; skill find-skills instalada | Commit + PR de `feat/backend-health` → 0.1.5 test con `@WebMvcTest`. Pendiente: instalar `jdtls` para el plugin jdtls-lsp; mini reto del ADR-0005 |
| 2026-11-30 | 3 | PR #1 (`feat/backend-health`) integrado. 0.1.5: `HealthControllerTest` con `@WebMvcTest` + `MockMvc` (patrón AAA); verificado el import nuevo de Boot 4 (`org.springframework.boot.webmvc.test.autoconfigure`); `mvnw test` → 2 tests verdes; test roto a propósito para leer el fallo; apunte 02 | Push + PR de `feat/health-test` → 0.1.6 generar frontend Angular 22. Pendiente: `jdtls`; mini retos de los apuntes 01 y 02 |
| 2026-12-03 | 4 | PR #2 (`feat/health-test`) integrado. Pendientes cerrados: `jdtls` 1.63.0 instalado (ver SETUP-WINDOWS §9); mini retos 01 y 02: `GET /api/version` (config con `@Value`) y su test con `MockMvcTester`; `mvnw test` → 3 tests verdes. Nueva regla: los mini retos son trozos reales del roadmap | Commits + PR de `feat/backend-version` → 0.1.6 generar frontend Angular 22. Pendiente: comprobar que el plugin jdtls-lsp carga en una sesión nueva |
| 2026-12-03 | 5 | PR #3 (`feat/backend-version`) integrado. Nueva tarea 0.1.6 (sistema de diseño); las siguientes de v0.1 corren un número. Documentación oficial verificada (theming M3 de Angular Material y Tailwind v4: `@theme inline`, sin Sass). 3 direcciones en artifact privado → elegida Plaza + indicador semicircular de Bitácora; maquetas de 9 pantallas ajustadas con comentarios del autor (login sin ejemplos de programador; diálogo prellenado por la IA + variante manual); DESIGN.md, ADR-0007, apunte 03; las maquetas quedan fuera de git | Commits + PR de `docs/ui-design` → mini reto 03 (contraste oscuro) → 0.1.7 generar frontend Angular 22 con el tema. Pendiente: decidir símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-04 | 6 | PR #4 (`docs/ui-design`) integrado. Mini reto 03 resuelto con ayuda: contraste del modo oscuro completado en DESIGN.md (todos los pares pasan AA) | Commit + PR de `docs/dark-contrast` → 0.1.7 generar frontend Angular 22 con el tema. Pendiente: decidir símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-04 | 7 | PR #5 (`docs/dark-contrast`) integrado. 0.1.7: el autor generó `frontend/` (Angular 22.3, zoneless, strict, Vitest, `.nvmrc` 24), tema de Material con paletas de marca, Tailwind v4 y página de muestra temporal; verificado en claro y oscuro; tests (2) y build correctos; DESIGN.md ajustado con lo verificado; apunte 04 | Commit + PR de `feat/frontend-setup` → mini reto 04 (botón de tema) → 0.1.8 `HttpClient` + health + CORS. Pendiente: decidir símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-05 | 8 | PR #6 (`feat/frontend-setup`) integrado. 0.1.8: CORS configurable en el backend (test primero), environments en Angular, `HealthService` con `HttpClient` y estado con signals; `mvnw test` → 5 verdes, `npm test` → 4 verdes; probado de punta a punta (OK y error); apunte 05 | Commit + PR de `feat/health-connection` → 0.1.9 Dockerfile del backend. Pendiente: mini retos 04 (botón de tema) y 05 (reintentar); símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-05 | 9 | PR #7 (`feat/health-connection`) integrado. 0.1.9: Dockerfile multi-stage (capas, usuario sin privilegios), `.dockerignore` y puerto desde `PORT`; con `-m 512m` arranca en 10,9 s, responde `/api/health` y usa 150-160 MiB; imagen de 498 MB; apunte 06 | Commit + PR de `feat/backend-docker` → 0.1.10 desplegar en Render. Pendiente: mini retos 04, 05 y 06; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-05 | 10 | PR #8 (`feat/backend-docker`) integrado. 0.1.10: backend desplegado en Render Free con Docker (`https://careerpilot-api-e842.onrender.com`); `/api/health` y `/api/version` responden en producción; apunte 07 | Commit + PR de `docs/deploy-render` → 0.1.11 frontend en Netlify. Pendiente: medir arranque en frío y memoria en Render (en la 0.1.11); mini retos 04-07; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-06 | 11 | PR de `docs/deploy-render` integrado. 0.1.11: frontend en Netlify (`https://careerpilot-latam.netlify.app`) con `netlify.toml` (base `frontend`, redirección SPA, build omitido si no cambia el frontend); `apiUrl` de producción apunta a Render; `CORS_ALLOWED_ORIGINS` en Render; aviso "despertando servidor" y botón de reintento (resuelve el mini reto 05), con tests (6 verdes); verificado: la página muestra "Servidor: OK" y un origen desconocido recibe 403; apunte 08. **Meta de la semana 1 cumplida** | Commit + PR de `docs/netlify-note` → 0.1.12 CI en GitHub Actions. Pendiente: medir arranque en frío y memoria en Render y ajustar el umbral de 3 s; mini retos 04, 06, 07 y 08; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-06 | 12 | PR #11 (`docs/netlify-note`) integrado. 0.1.12: workflow `ci.yml` con jobs `backend` (Java 21, `mvnw verify`) y `frontend` (Node 24, `npm ci`, tests, build) en paralelo, con cachés, permisos mínimos y cancelación de ejecuciones obsoletas; verde en 19 s y 25 s; fallo a propósito + `git revert`; ruleset `protect-main` (PR obligatorio, checks obligatorios, sin force push); apunte 09 | Commit + PR de `docs/ci-note` → 0.1.13 CD: imagen a GHCR y deploy hook de Render. Pendiente: medir arranque en frío y memoria en Render; mini retos 04, 06, 07, 08 y 09; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-06 | 13 | PR de `docs/ci-note` integrado. 0.1.13: job `deliver-backend` (solo en `main`, tras los checks) que construye la imagen una vez, la publica en GHCR (`latest` y SHA, paquete público) y llama al deploy hook de Render con la etiqueta del commit; servicio nuevo de Render tipo *Existing Image* (Free) y secreto `RENDER_DEPLOY_HOOK_URL`; frontend apunta al servicio nuevo; servicio antiguo borrado tras verificar. Se descubrió que el `ignore` de Netlify omitía todos los builds (corre dentro de `frontend/`) y se corrigió; apunte 10. **v0.1 completa** | Commit + PR de `docs/cd-note` → v0.2: 0.2.1 `docker-compose` con PostgreSQL + pgvector. Pendiente: medir arranque en frío y memoria en Render; mini retos 04, 06-10; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-08 | 14 | PR #17 (`docs/cd-note`) integrado. Plan de 0.2.1-0.2.3 aprobado. 0.2.1: `docker-compose.yml` con `pgvector/pgvector:0.8.7-pg17`, puerto local 5433 (el 5432 lo ocupa un PostgreSQL de Windows), volumen, healthcheck y `.env`; `vector 0.8.7` verificada con `psql`; resueltos un error en el script de init y un `$` en la contraseña; apunte 11 | Commit + PR de `feat/local-database` → 0.2.2 y 0.2.3 juntas en `feat/users-schema`. **Antes de integrar esa rama:** definir `SPRING_AUTOCONFIGURE_EXCLUDE` en Render. **Antes de integrar la 0.2.4:** hacer la 0.2.9 (Neon). Pendiente: medir arranque en frío y memoria en Render; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-08 | 15 | PR #18 (`feat/local-database`) integrado; su despliegue falló al descargar Maven y pasó al repetirlo. 0.2.2: JPA + Flyway, perfil `dev`, `V1__create_users.sql`, `User` y `UserRepository`. 0.2.3: `TestcontainersConfiguration` y `UserRepositoryTest`; `mvnw verify` → 8 verdes. Variable `SPRING_AUTOCONFIGURE_EXCLUDE` en Render (producción aún sin base); apunte 12 | Commit + PR de `feat/users-schema` → **0.2.9 (Neon) antes de integrar la 0.2.4**, borrando la variable de Render. En v0.4, activar `vector` con una migración de Flyway. Pendiente: medir arranque en frío y memoria en Render; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-08 | 16 | PR #19 (`feat/users-schema`) integrado. 0.2.9 (parcial, adelantada): base en Neon Free (PostgreSQL 17, `us-east-1`), variables `SPRING_DATASOURCE_*` en Render, retirada `SPRING_AUTOCONFIGURE_EXCLUDE`; Flyway aplicó V1 en producción; pool de HikariCP reducido; apunte 13. Spring tardó 80,6 s en arrancar en Render | Commit + PR de `feat/neon-database` → 0.2.4 registro con BCrypt. La 0.2.9 se cierra al verificar registro/login en la URL pública (tras 0.2.5). Pendiente: medir el arranque en frío completo y la memoria en Render, y valorar optimizar el arranque; símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-09 | 17 | PR #20 (`feat/neon-database`) integrado. 0.2.4: `POST /api/auth/register` (validación, BCrypt, `ProblemDetail`) con los tests escritos primero; `mvnw verify` → 12 verdes; probado en local (201 y 409); apunte 14. Arranque en frío medido: 98,5 s | PR de `feat/auth-register` integrado y registro verificado en la URL pública (usuario de prueba `demo@example.com`) → 0.2.5 login con JWT. Pendiente: reducir el arranque en frío y medir la memoria en Render; límite de peticiones al registro (en 1.1); símbolo del logo; comprobar plugin jdtls-lsp |
| 2026-12-09 | 18 | Sesión de dudas de producto (sin código): stack vs. alternativas; Python solo para calibración (0.5.4) y evals (v2), fuera de producción; opciones móviles (responsive → PWA → Capacitor Android); aspectos legales y de seguridad → nuevas tareas 0.5.9 y 1.6-1.11, 1.1 ampliada, v1 pasa a semanas 14-17; monetización conversada (sin tareas) | 0.2.5 login con JWT. Antes de integrar: commit + PR de este cambio del ROADMAP (`docs/legal-security-roadmap`) |
| 2026-12-22 | 19 | PR #23 (`docs/legal-security-roadmap`) integrado. 0.2.5: `POST /api/auth/login` y `GET /api/auth/me` con JWT HS256 (Spring Security 7, resource server de Nimbus), cadena stateless, `JWT_SECRET` obligatorio, mismo mensaje y mismo coste de BCrypt para email inexistente; tests escritos primero (`AuthLoginTest`); `mvnw verify` → 20 verdes; probado en local; ADR-0008; apunte 15; sección «Calendario y ritmo» con fechas objetivo, pronóstico y semáforo. PR #25 (`feat/auth-login`) integrado con `JWT_SECRET` ya creado en Render; **0.2.9 cerrada**: registro, login y `/me` verificados en producción (usuario de prueba `prueba@example.com`; la URL vigente del backend es `careerpilot-backend-t71j`, la anterior `careerpilot-api-e842` ya no existe) | Commit + PR de `docs/session-19` → UI de login (0.2.7 y 0.2.8; la 0.2.6 Swagger puede esperar). Vigilar el calendario: v0.5 y v1 salen al límite del semáforo. Pendiente: reducir el arranque en frío y medir la memoria en Render; límite de peticiones en login y registro (1.1); símbolo del logo; comprobar plugin jdtls-lsp |
