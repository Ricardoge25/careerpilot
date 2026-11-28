# CareerPilot 🧭

> **ES** — Copiloto de búsqueda de empleo con IA para vacantes de Latinoamérica en español: tracker Kanban de
> postulaciones, análisis de vacantes con extracción estructurada y *match score* semántico y explicado contra tu CV.
>
> **EN** — AI-powered job search copilot focused on Spanish-language LATAM job postings: a Kanban application
> tracker, structured job-posting extraction and an explainable semantic match score against your résumé.

🚧 **Estado / Status:** v0.0 — cimientos del proyecto / project foundations. Ver [docs/ROADMAP.md](docs/ROADMAP.md).

## Stack

| Capa / Layer | Tecnología / Technology |
|---|---|
| Backend | Java 21 · Spring Boot 4.1 · Spring AI 2.0 · Spring Data JPA · Flyway · Spring Security (JWT) · springdoc-openapi |
| Base de datos / Database | PostgreSQL + pgvector (Docker local · Neon Free) |
| IA / AI | Ollama (dev) · Gemini API Free tier (prod) — proveedor intercambiable |
| Frontend | Angular 22 (standalone, signals, zoneless) · TypeScript strict · Angular Material · Tailwind CSS |
| Tests | JUnit 5 · Testcontainers |
| CI/CD | GitHub Actions · GitHub Container Registry |
| Hosting | Netlify (frontend) · Render Free (backend, Docker) |
| Cloud (v2) | AWS con Terraform — ver [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |

## Estructura / Layout

```
backend/   Spring Boot API
frontend/  Angular app
infra/     docker-compose (local) + Terraform (AWS, v2)
docs/      roadmap, arquitectura, ADRs, apuntes de aprendizaje
```

## Documentación / Docs

- [Arquitectura](docs/ARCHITECTURE.md) · [Roadmap](docs/ROADMAP.md) · [Instalación en Windows](docs/SETUP-WINDOWS.md)
- [Decisiones de arquitectura (ADR)](docs/adr/) · [Apuntes de aprendizaje](docs/aprendizaje/)

## Licencia / License

MIT (por definir en v0.1 / to be added in v0.1).
