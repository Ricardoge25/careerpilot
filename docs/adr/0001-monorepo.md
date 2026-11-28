# ADR-0001: Monorepo con backend, frontend, infra y docs

- **Estado:** Aceptado
- **Fecha:** 2026-11-27

## Contexto
Un solo desarrollador, ~10 h/semana, proyecto de portafolio. Backend (Java), frontend (Angular) e
infraestructura (Docker, Terraform) evolucionan juntos: un cambio de API suele tocar back y front a la vez.

## Decisión
Un único repositorio público con carpetas `backend/`, `frontend/`, `infra/` y `docs/`. Cada carpeta mantiene su
propia herramienta de build (Maven y npm); no usamos herramientas de monorepo (Nx, Bazel).

## Alternativas consideradas
- **Dos repos (api / web):** más ceremonias (dos PRs por feature, versiones cruzadas) sin beneficio para una persona.
- **Nx/Turborepo:** potentes, pero añaden una curva de aprendizaje que no aporta al objetivo.

## Consecuencias
- ✅ Un PR = una feature completa; los reclutadores ven todo el sistema en un sitio.
- ✅ Un solo lugar para docs, ADRs y CI.
- ⚠️ La CI debe filtrar por rutas (`paths:` en GitHub Actions) para no compilar el backend cuando solo cambia el frontend.
