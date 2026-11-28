# Arquitectura — CareerPilot

## 1. Visión general

CareerPilot es una aplicación de tres capas clásica (**SPA → API REST → base de datos**) a la que se suma un
**proveedor de IA** detrás de una interfaz intercambiable.

| Componente | Responsabilidad |
|---|---|
| **Frontend Angular** | UI: login, tablero Kanban, subida de CV, análisis de vacantes. Solo habla con la API por HTTPS + JWT. |
| **Backend Spring Boot** | Reglas de negocio, seguridad, orquestación de IA (extracción, embeddings, match), cuotas y caché. |
| **PostgreSQL + pgvector** | Datos relacionales (usuarios, postulaciones, análisis) **y** vectores (fragmentos del CV) en la misma BD. |
| **Proveedor de IA** | Ollama en desarrollo; Gemini API (capa gratuita) en producción. Se cambia por configuración (ADR-0002). |

Principio clave: **diseño agnóstico de la nube**. Todo se empaqueta en Docker y se configura con variables de
entorno, así que el mismo contenedor corre en el portátil, en Render o en AWS sin cambiar código.

## 2. Arquitectura actual (100 % gratuita)

```mermaid
flowchart LR
    user([Usuario en el navegador])

    subgraph netlify[Netlify - CDN gratuita]
        spa[Angular 22 SPA<br/>archivos estáticos]
    end

    subgraph render[Render Free - 512 MB, duerme tras 15 min]
        api[Spring Boot 4.1 API<br/>contenedor Docker]
    end

    subgraph neon[Neon Free - Postgres serverless]
        db[(PostgreSQL + pgvector)]
    end

    subgraph google[Google AI Studio - capa gratuita]
        gemini[Gemini Flash-Lite<br/>+ modelo de embeddings]
    end

    subgraph github[GitHub]
        repo[Repositorio publico]
        actions[GitHub Actions<br/>CI/CD]
        ghcr[GHCR<br/>imagenes Docker]
    end

    user -->|HTTPS| spa
    spa -->|REST + JWT| api
    api -->|JDBC / SQL + vectores| db
    api -->|HTTPS API key| gemini

    repo --> actions
    actions -->|docker push| ghcr
    actions -->|deploy hook| api
    actions -->|build y deploy| spa
```

### Desarrollo local

```mermaid
flowchart LR
    dev([Tu laptop - Windows 11])
    ng[ng serve<br/>localhost:4200]
    boot[Spring Boot perfil dev<br/>localhost:8080]
    pg[(Docker: Postgres + pgvector<br/>localhost:5432)]
    ollama[Ollama<br/>localhost:11434<br/>qwen2.5:3b + nomic-embed-text]
    gem[Gemini API<br/>perfil gemini opcional]

    dev --> ng -->|proxy /api| boot
    boot --> pg
    boot --> ollama
    boot -.-> gem
```

### Particularidades de la capa gratuita y cómo las manejamos

| Limitación | Mitigación |
|---|---|
| Render Free duerme tras ~15 min sin tráfico y tarda ~1 min en despertar | Aviso "Despertando servidor…" en Angular; `GET /api/health` al cargar la app |
| Render Free: 512 MB RAM y disco efímero | JVM con `-XX:MaxRAMPercentage=75 -XX:+UseSerialGC`; no se guardan archivos en disco (ADR-0004) |
| Gemini Free: límites bajos por minuto/día (consultar tabla en AI Studio) | Flash-Lite para extracción, caché por hash, reintentos con backoff ante 429, cuota diaria por usuario |
| Neon Free: ~1 GB de almacenamiento y la compute se suspende sin uso | Solo texto + vectores (no PDFs); la primera consulta tras suspensión puede tardar algo más |

## 3. Flujo principal: "Analizar vacante"

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant A as Angular
    participant S as Spring Boot
    participant C as Cache (tabla analysis)
    participant L as LLM (Ollama/Gemini)
    participant V as pgvector (fragmentos del CV)

    U->>A: Pega el texto de la vacante y pulsa "Analizar"
    A->>S: POST /api/analyses {text} + JWT
    S->>S: Valida JWT y cuota diaria del usuario
    S->>C: Busca por SHA-256 del texto
    alt Ya analizada
        C-->>S: Requisitos en JSON
    else Nueva
        S->>L: Prompt de extracción (salida estructurada)
        L-->>S: JSON {skills, seniority, modalidad, salario}
        S->>C: Guarda resultado
    end
    loop Por cada skill requerida
        S->>L: Embedding de la skill
        S->>V: Busca fragmentos similares del CV del usuario
        V-->>S: Fragmentos + similitud
    end
    S->>L: Prompt de explicación con evidencias
    L-->>S: Qué cumplo, qué me falta, qué destacar
    S-->>A: 200 {score, cumple[], falta[], destacar[]}
    A-->>U: Muestra score y recomendaciones
```

## 4. Arquitectura objetivo en AWS (v2, ventana temporal)

```mermaid
flowchart LR
    user([Usuario])

    subgraph aws[AWS Cloud - una Region, p. ej. us-east-1]
        cf[CloudFront<br/>CDN - edge locations]
        s3[(S3 bucket<br/>Angular estatico)]

        subgraph vpc[VPC]
            subgraph pub[Subred publica]
                alb[Application Load Balancer]
            end
            subgraph priv[Subred privada]
                ecs[ECS Fargate o EC2<br/>contenedor Spring Boot]
                rds[(RDS PostgreSQL<br/>+ pgvector)]
            end
        end

        ecr[ECR<br/>registro de imagenes]
        sm[Secrets Manager<br/>JWT secret, DB password, API key]
        cw[CloudWatch<br/>logs, metricas, alarmas]
        budgets[AWS Budgets<br/>alerta de costo]
    end

    gemini[Gemini API]
    gha[GitHub Actions<br/>Terraform + docker push]

    user -->|HTTPS| cf
    cf --> s3
    cf -->|/api/*| alb
    alb --> ecs
    ecs --> rds
    ecs -->|lee secretos| sm
    ecs -->|logs| cw
    ecs --> gemini
    ecr -->|pull imagen| ecs
    gha --> ecr
    gha -->|terraform apply / destroy| aws
```

> Para ahorrar, la variante más barata del plan gratuito es **EC2 t3.micro/t2.micro con Docker** en lugar de
> ECS Fargate + ALB (el ALB no siempre entra en la capa gratuita). Se decidirá en un ADR al llegar a v2,
> revisando las condiciones vigentes del plan gratuito de AWS.

### Glosario Cloud Practitioner de cada servicio

| Servicio | Categoría (examen) | Qué hace en CareerPilot | Conceptos del examen |
|---|---|---|---|
| **S3** | Storage | Guarda los archivos estáticos de Angular | Almacenamiento de objetos, durabilidad 11 nueves, buckets, clases de almacenamiento |
| **CloudFront** | Networking & Content Delivery | Sirve la SPA rápido y con HTTPS desde *edge locations* | CDN, edge locations, caché, latencia baja |
| **ECR** | Containers | Registro privado de imágenes Docker | Servicio administrado, integración con ECS |
| **ECS Fargate** | Compute / Containers | Ejecuta el contenedor sin administrar servidores | Serverless compute, modelo de responsabilidad compartida |
| **EC2** | Compute | Alternativa: una VM pequeña con Docker | IaaS, tipos de instancia, On-Demand, capa gratuita |
| **RDS** | Database | PostgreSQL administrado (backups, parches) | Base de datos administrada, Multi-AZ, snapshots |
| **VPC** | Networking | Red privada: subred pública (ALB) y privada (app, BD) | Subredes, security groups, NACL, aislamiento |
| **Secrets Manager** | Security, Identity & Compliance | Guarda contraseñas y claves; la app las lee al arrancar | Gestión de secretos, rotación, principio de mínimo privilegio con IAM |
| **IAM** | Security | Roles para que ECS lea secretos y escriba logs | Usuarios, roles, políticas, MFA en cuenta root |
| **CloudWatch** | Management & Governance | Logs, métricas y alarmas | Monitoreo, observabilidad, alarmas |
| **AWS Budgets** | Cloud Financial Management | Avisa por email si el gasto previsto supera 1 USD | Gobernanza de costos, Cost Explorer, Pricing Calculator |
| **Region / AZ** | Global Infrastructure | Todo en una Region; RDS podría ir Multi-AZ | Regiones, zonas de disponibilidad, alta disponibilidad |

## 5. Decisiones relacionadas

- [ADR-0001 Monorepo](adr/0001-monorepo.md)
- [ADR-0002 Proveedor de IA intercambiable](adr/0002-proveedor-ia-intercambiable.md)
- [ADR-0003 Hosting gratuito](adr/0003-hosting-gratuito.md)
- [ADR-0004 No almacenar el PDF del CV](adr/0004-no-almacenar-pdf-cv.md)
