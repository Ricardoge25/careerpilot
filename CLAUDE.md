# CLAUDE.md — CareerPilot

Guía para Claude Code (y para cualquier persona que colabore) en este repositorio.

## 1. Qué es CareerPilot

Copiloto de búsqueda de empleo full stack con IA, enfocado en vacantes de **Latinoamérica y en español**.
Es la pieza central del portafolio de su autor (perfil: Full Stack → AI Engineer → Cloud/DevOps).

- **v1 (MVP publicable):** registro/login · tracker Kanban de postulaciones (Guardada, Aplicada, Entrevista,
  Oferta, Rechazada) con notas y fechas · subir CV en PDF → texto → fragmentos + embeddings · analizar
  vacante pegada → JSON estructurado (skills, seniority, modalidad, salario) + *match score* semántico y
  explicado (qué cumplo, qué me falta, qué destacar).
- **v2:** chat de entrevista con SSE · dashboard de brechas de skills · evals · registro de
  tokens/costo/latencia · servidor MCP del tracker · infraestructura AWS con Terraform.

Detalle y estado: [docs/ROADMAP.md](docs/ROADMAP.md). Arquitectura: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## 2. Restricción principal: presupuesto CERO

- Solo servicios gratuitos. **Nunca** proponer algo que pueda generar cobros sin avisar explícitamente antes.
- No activar facturación en Google AI Studio (pasar a "paid tier" cambia las reglas). No añadir tarjeta en
  Render/Neon/Netlify.
- AWS solo en ventanas temporales con plan gratuito, **AWS Budgets configurado primero** y `terraform destroy`
  al terminar.
- La demo pública tiene **cuota diaria de análisis IA por usuario** para proteger el límite gratuito de Gemini.

## 3. Stack (versiones verificadas en nov-2026)

| Área | Elección |
|---|---|
| Lenguaje backend | Java 21 (LTS, Eclipse Temurin) |
| Framework | Spring Boot 4.1.x (Spring AI 2.0 exige Boot ≥ 4.1) |
| IA | Spring AI 2.0.x · Ollama en dev (`qwen2.5:3b`, `nomic-embed-text`) · Gemini Flash-Lite en prod |
| Persistencia | Spring Data JPA · Flyway · PostgreSQL 17 + pgvector |
| Seguridad | Spring Security con JWT (email + contraseña, BCrypt) |
| API docs | springdoc-openapi (Swagger UI) |
| Tests | JUnit 5 · Mockito · Testcontainers |
| Build | Maven vía wrapper (`mvnw`) — no hace falta Maven global |
| Frontend | Angular 22 standalone + signals + zoneless · TypeScript strict (v6) · Angular Material · Tailwind |
| Node | 24 LTS vía **fnm** + `frontend/.nvmrc` (Angular 22 ya no soporta Node 20). El Node 22 global se conserva para otros proyectos |
| CI/CD | GitHub Actions · GitHub Container Registry (GHCR) |
| Hosting | Netlify (front) · Render Free Docker 512 MB (back) · Neon Free (BD) |
| IaC (v2) | Terraform para AWS en `infra/terraform` |

> Antes de fijar una versión o usar una API que no conozcas con certeza, **consultar la documentación
> oficial** (context7 o web). Las versiones de esta tabla se revisan al inicio de cada hito.

## 4. Estructura del monorepo

```
CareerPilot/
├── backend/            # API Spring Boot (Maven). Paquetes por feature: auth/, tracker/, cv/, analysis/, ai/, common/
├── frontend/           # App Angular. src/app/{core,shared,features/<feature>}
├── infra/
│   ├── docker/         # docker-compose.yml local (Postgres+pgvector, Ollama opcional)
│   └── terraform/      # (v2) AWS
├── docs/
│   ├── ROADMAP.md      # plan y estado — se actualiza al cerrar CADA sesión
│   ├── ARCHITECTURE.md # diagramas Mermaid
│   ├── SETUP-WINDOWS.md
│   ├── design/         # DESIGN.md (tokens, tema M3 + Tailwind); mockups/ es privado (ignorado por git)
│   ├── adr/            # NNNN-titulo.md (plantilla en 0000-template.md)
│   └── aprendizaje/    # NN-nombre-feature.md (un apunte por feature)
├── .github/workflows/  # CI/CD
└── CLAUDE.md
```

## 5. Convenciones

### Idioma
- **Código, identificadores, commits, nombres de ramas y mensajes de log: inglés.**
- **Documentación (`docs/`), apuntes y explicaciones al usuario: español.** README bilingüe.
- Los textos visibles de la UI: español (la app es para LATAM), centralizados para poder traducir después.

### Git
- Rama principal: `main` (siempre desplegable). **Una rama por feature**: `feat/<nombre>`, `fix/<nombre>`,
  `docs/<nombre>`, `chore/<nombre>`, `ci/<nombre>`.
- **Conventional Commits**: `tipo(ámbito opcional): descripción en imperativo`.
  Tipos: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`, `ci`, `build`, `perf`.
  Ej.: `feat(tracker): add drag and drop between columns`.
- Integrar a `main` vía Pull Request (aunque sea un solo autor) para practicar el flujo real.
- **Nunca** commitear secretos. Variables sensibles en `.env` (ignorado) y `.env.example` con valores falsos.

### Backend
- Arquitectura en capas por feature: `controller` → `service` → `repository`, DTOs como `record`.
- Validación con Jakarta Validation; errores con `ProblemDetail` (RFC 9457) en un `@RestControllerAdvice`.
- Migraciones solo con Flyway (`V1__descripcion.sql`); nunca `ddl-auto=update` fuera de pruebas.
- Configuración por perfiles: `dev` (Ollama, Docker local), `gemini` (Gemini en local), `prod`.
- Todo acceso a IA pasa por interfaces propias (p. ej. `JobPostingExtractor`) para poder cambiar proveedor y testear con dobles.
- Llamadas a IA: timeout, reintentos con backoff ante 429, caché por hash del texto de entrada.

### Frontend
- Componentes standalone, `signal()`/`computed()` para estado, `inject()` en vez de constructor DI,
  control flow `@if/@for`, sin Zone.js.
- `HttpClient` con interceptores (JWT, errores, aviso "despertando servidor").
- TypeScript `strict: true`; sin `any` salvo justificación.

### Pruebas
- Backend: unitarias con JUnit 5 + Mockito; integración con Testcontainers (Postgres real con pgvector).
- La IA no se llama en tests unitarios: se usan dobles; los evals (v2) son una suite aparte.

## 6. Comandos útiles (PowerShell)

```powershell
# Backend (desde backend/)
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev   # levantar API en http://localhost:8080
.\mvnw.cmd test                                             # tests
.\mvnw.cmd verify                                           # build completo + tests de integración

# Frontend (desde frontend/)
npm install
npm start               # ng serve → http://localhost:4200
npm test
npm run build

# Infraestructura local (desde la raíz)
docker compose -f infra/docker/docker-compose.yml up -d     # Postgres + pgvector
docker compose -f infra/docker/docker-compose.yml down

# IA local
ollama pull qwen2.5:3b
ollama pull nomic-embed-text
ollama list
```

> Los comandos de backend/frontend existirán a partir de v0.1 (los proyectos aún no se han generado).

### Entorno del autor (no romper otros proyectos)
- En el equipo conviven Java 8, JDK 20, Java 24 y Temurin 21: **nunca proponer desinstalar versiones**.
  CareerPilot usa `JAVA_HOME` (→ 21) vía `mvnw`; el `java` del `PATH` puede ser otra versión.
- Node se gestiona con fnm; el CLI de Angular se usa local al proyecto (`npx` / `npm run`), no global.

## 7. Reglas del "modo tutor" (OBLIGATORIAS)

El autor está aprendiendo este stack (Java: programación funcional; aún sin JUnit/Spring; Angular y
TypeScript desde cero; estudiando AWS Cloud Practitioner). Dedica ~10 h/semana. Por eso:

1. **Plan corto primero y esperar OK** antes de implementar cualquier feature.
2. **Código completo y funcional** de cada feature, asumiendo que no conoce los conceptos.
3. **Pasos pequeños**: tras cada paso, indicar *exactamente* qué comando correr y qué salida debería ver.
4. Por cada feature, crear/actualizar `docs/aprendizaje/NN-nombre-feature.md` con:
   - Qué hace cada archivo nuevo o modificado y por qué existe.
   - El flujo completo de un request (clic en Angular → backend → base de datos → vuelta).
   - Conceptos usados (Java, Spring, Angular, TypeScript, IA, DevOps) con ejemplos simples y el módulo de
     curso relacionado.
   - Un **mini reto de 15-30 min** con pistas para implementar solo. **El reto debe hacer avanzar el
     proyecto:** es un trozo real y pequeño de la tarea actual o de la siguiente del ROADMAP, que se integra
     en `main`. Nada de ejercicios aislados solo para practicar un concepto, ni variantes que el proyecto no
     necesite.
   - **2-3 preguntas de entrevista técnica** con respuesta modelo.
5. **Explicar cada comando de git la primera vez** que aparece (y marcarlo en el apunte).
6. Decisiones de arquitectura relevantes → **ADR corto** en `docs/adr/`.
7. **Al cerrar cada sesión, actualizar `docs/ROADMAP.md`** (tareas hechas, siguiente paso, registro de sesión) y
   **recalcular el calendario**: añadir una fila al "Historial de ritmo", actualizar las fechas de pronóstico y el
   semáforo, y avisar al autor si algún hito pasa a 🔴 o 🟢 (con las tareas que se podrían recortar o adelantar).
8. Usar versiones estables actuales y verificar la documentación oficial cuando haya dudas.
9. Explicar servicios de AWS con vocabulario del examen Cloud Practitioner.
10. No hacer commits/push por cuenta propia salvo que el autor lo pida: darle los comandos para que los corra.

## 8. Herramientas de Claude Code en este proyecto

Plugins activos (catálogo de claude.ai):
- **jdtls-lsp** — inteligencia de código Java (requiere `jdtls` instalado, ver SETUP-WINDOWS).
- **typescript-lsp** — inteligencia de código TypeScript (requiere `typescript-language-server`).
- **Security Guidance** — avisos de seguridad al editar (secretos, inyección, XSS…).
- **frontend-design** — guía de diseño de UI.

Pendiente para v2: **terraform** (MCP de HashiCorp).

Skills/comandos integrados útiles: `/code-review` (revisar el diff), `/security-review`, `/simplify`.
Documentación actualizada de librerías: servidor context7.

Descubrir más skills/plugins: pedir a Claude que busque en el catálogo (equivale a "find-skills").
La skill comunitaria `find-skills` (skills.sh) se instala con `npx` y descarga código de terceros: revisarla
antes y ejecutarla manualmente solo si se decide usarla.
