# ADR-0003: Hosting gratuito — Netlify + Render + Neon, diseño agnóstico de la nube

- **Estado:** Aceptado
- **Fecha:** 2026-11-27

## Contexto
La demo debe estar pública 24/7 a costo cero, y a la vez el proyecto debe demostrar habilidades AWS.
La capa gratuita de AWS no es permanente para todos los servicios y un descuido puede generar cobros.

## Decisión
- **Frontend:** Netlify (CDN gratuita para archivos estáticos).
- **Backend:** imagen Docker publicada en GHCR y ejecutada en **Render Free** (512 MB; duerme tras ~15 min).
- **Base de datos:** **Neon Free** (PostgreSQL serverless con pgvector).
- **Diseño agnóstico:** todo configurado con variables de entorno (`SPRING_DATASOURCE_URL`, `JWT_SECRET`,
  `GEMINI_API_KEY`…). El mismo contenedor corre en AWS (v2) con Terraform en una ventana temporal y luego se destruye.

## Alternativas consideradas
- **AWS permanente:** riesgo de cobros; RDS/ALB no son gratis indefinidamente.
- **Render Postgres Free:** caduca a las pocas semanas; Neon no caduca.
- **Fly.io / Railway:** sus planes gratuitos cambiaron y requieren tarjeta o tienen créditos limitados.

## Consecuencias
- ✅ 0 USD/mes, sin tarjeta de crédito.
- ⚠️ *Cold start* de ~1 min en Render → aviso "Despertando servidor…" en la UI.
- ⚠️ 512 MB obliga a ajustar la JVM (`-XX:MaxRAMPercentage=75`, `-XX:+UseSerialGC`, pocos hilos).
- ⚠️ Disco efímero: nada de archivos locales (ver ADR-0004).
