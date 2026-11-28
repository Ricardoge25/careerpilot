# 00 — Cimientos del proyecto (sesión 1)

Esta sesión no tiene código de la app: preparamos el terreno. Aun así hay conceptos que te preguntarán en
entrevistas y que usarás todas las semanas.

## 1. Archivos creados y por qué existen

| Archivo | Para qué sirve |
|---|---|
| `CLAUDE.md` | "Manual del proyecto" que Claude Code lee al empezar cada sesión: stack, convenciones y reglas del modo tutor. También sirve a cualquier humano que llegue al repo. |
| `README.md` | La portada del repo en GitHub. Es lo primero que ve un reclutador. |
| `docs/ROADMAP.md` | El plan por hitos con tareas pequeñas y criterio de "hecho". Se actualiza al cerrar cada sesión. |
| `docs/ARCHITECTURE.md` | Cómo encajan las piezas, con diagramas Mermaid (texto que GitHub dibuja como diagrama). |
| `docs/SETUP-WINDOWS.md` | Qué instalar y cómo verificarlo. |
| `docs/adr/*.md` | Registro de decisiones de arquitectura (ver concepto abajo). |
| `.gitignore` | Lista de archivos que Git **no** debe guardar: compilados, `node_modules`, y sobre todo secretos (`.env`). |
| `.gitattributes` | Normaliza finales de línea (Windows usa CRLF, Linux LF). Evita "diffs" falsos en todo el archivo. |
| `.editorconfig` | Formato común (indentación, UTF-8) para IntelliJ y VS Code. |
| `backend/.gitkeep`, etc. | Git no guarda carpetas vacías; un archivo vacío las mantiene en el repo. |

## 2. Flujo de un request (vista previa)

Aún no hay código, pero así será el viaje que construiremos en v0.1:

1. Abres la URL de **Netlify** → el navegador descarga la app Angular (HTML/JS/CSS estáticos).
2. Angular ejecuta `HttpClient.get('/api/health')` → viaja por HTTPS a **Render**.
3. Render despierta el contenedor Docker si dormía (de ahí el aviso "Despertando servidor…").
4. **Spring Boot** recibe la petición en un `@RestController` y responde `{"status":"UP"}` en JSON.
5. Angular guarda la respuesta en un `signal` y la vista se re-renderiza mostrando "OK".

En v0.2 añadiremos el salto a la base de datos: controller → service → repository (JPA) → PostgreSQL.

## 3. Conceptos

### Monorepo
Un único repositorio con varios proyectos. Ejemplo: cambias el nombre de un campo en la API y en el mismo
commit actualizas Angular. Lo usan Google o Meta a gran escala; para nosotros, simplifica. Ver ADR-0001.
*Curso relacionado:* Git/GitHub (organización de repositorios).

### ADR (Architecture Decision Record)
Un documento corto que responde "¿por qué está hecho así?". Ejemplo: dentro de 6 meses alguien pregunta por qué
no guardamos el PDF → ADR-0004 lo explica con contexto y alternativas. Clave: **no se editan**, se reemplazan
con un ADR nuevo si la decisión cambia.
*Curso relacionado:* Arquitectura de software / buenas prácticas.

### Conventional Commits
Formato de mensajes: `tipo(ámbito): descripción`. Ejemplos:
- `feat(auth): add login endpoint` → nueva funcionalidad.
- `fix(tracker): keep card in column when request fails` → corrección.
- `docs: add architecture diagrams` → solo documentación.

Permite generar *changelogs* automáticos y versionar con SemVer (`feat` → versión menor, `fix` → parche).
*Curso relacionado:* Git.

### Git básico (los comandos que usarás hoy)
| Comando | Qué hace | Analogía |
|---|---|---|
| `git init -b main` | Convierte la carpeta en repositorio con rama `main` | Abrir un álbum de fotos vacío |
| `git status` | Muestra qué cambió y qué está preparado | Ver qué fotos están sobre la mesa |
| `git add .` | Prepara (*stage*) todos los cambios para el próximo commit | Elegir las fotos que pegarás |
| `git commit -m "..."` | Guarda una "foto" del proyecto con un mensaje | Pegar las fotos con una nota |
| `git log --oneline` | Historial resumido | Hojear el álbum |
| `gh repo create` | Crea el repo en GitHub y lo conecta como `origin` | Hacer una copia del álbum en la nube |
| `git push` | Sube tus commits a GitHub | Sincronizar la copia |

### Presupuesto cero como requisito de arquitectura
Las restricciones de costo cambian el diseño: por eso hay caché de IA, cuota por usuario, JVM ajustada y
aviso de *cold start*. En entrevistas, demostrar que diseñas **con** restricciones vale mucho.
*Curso relacionado:* AWS Cloud Practitioner — dominio "Billing, Pricing and Support".

## 4. Mini reto (15-30 min)

**Escribe tu primer ADR:** `docs/adr/0005-angular-material-y-tailwind.md` usando `0000-template.md`.
Decide y justifica por qué usamos **Angular Material + Tailwind** juntos en lugar de solo uno.

Pistas:
- Material aporta componentes accesibles (diálogos, datepicker, tablas); Tailwind aporta utilidades de layout y espaciado.
- Piensa en un riesgo: ¿pueden chocar estilos? (busca "Tailwind preflight Angular Material").
- Mantén cada sección en 2-4 líneas. Commit sugerido: `docs(adr): add 0005 ui libraries decision`.

## 5. Preguntas de entrevista

**1. ¿Qué es un ADR y por qué lo usarías en un proyecto pequeño?**
> Un registro corto de una decisión de arquitectura con su contexto, alternativas y consecuencias. Incluso en
> un proyecto pequeño evita repetir discusiones, ayuda a quien llega nuevo (o a mí en 6 meses) y muestra en
> una entrevista que tomo decisiones razonadas y no por moda.

**2. ¿Monorepo o multirepo? ¿Cuándo elegirías cada uno?**
> Monorepo cuando los componentes cambian juntos y el equipo es pequeño: un PR por feature, CI y docs
> centralizados. Multirepo cuando equipos independientes despliegan a ritmos distintos o se necesitan permisos
> separados. En CareerPilot elegí monorepo (ADR-0001) y mitigo el costo de CI filtrando workflows por ruta.

**3. ¿Por qué no hay que subir el archivo `.env` a Git y qué haces si ocurre por error?**
> Porque contiene secretos (contraseñas, API keys) y el historial de Git es permanente: borrarlo en un commit
> nuevo no lo elimina del historial y en un repo público se filtra en minutos. Si ocurre: **revocar y rotar el
> secreto de inmediato**, luego limpiar el historial (p. ej. `git filter-repo`) y añadirlo a `.gitignore`.
> Usamos `.env.example` con valores falsos para documentar las variables.
