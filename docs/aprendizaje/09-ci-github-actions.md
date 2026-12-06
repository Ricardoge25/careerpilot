# 09 — Integración continua con GitHub Actions (tarea 0.1.12)

Cada PR se construye y se prueba solo, y `main` queda protegida: no admite cambios sin los checks en verde.
Ramas: `ci/build-and-test` (workflow) y `docs/ci-note` (este apunte).

## 1. Archivos y configuración

| Elemento | Para qué sirve |
|---|---|
| `.github/workflows/ci.yml` | El workflow: dos jobs, `backend` y `frontend`. |
| Ruleset `protect-main` (en GitHub) | Regla de la rama `main`; vive en la configuración del repo, no en el código. |

Contenido del ruleset: PR obligatorio (0 aprobaciones, trabajas solo), checks `Backend (build and test)` y
`Frontend (test and build)` obligatorios, sin *force push* y sin borrar la rama.

## 2. Flujo completo

1. Haces `git push` de una rama y abres un PR.
2. GitHub detecta el evento `pull_request` y lee `.github/workflows/ci.yml`.
3. Arranca **dos máquinas virtuales Linux nuevas**, una por job, en paralelo.
4. Cada una descarga el código, instala la herramienta (Java 21 o Node 24, con caché) y ejecuta los comandos.
5. Si un comando termina con código distinto de 0, el job falla y el PR muestra un check en rojo.
6. El ruleset bloquea el botón de integrar mientras algún check obligatorio no esté en verde.
7. Al integrar, el evento `push` a `main` vuelve a ejecutar el CI sobre el resultado final.

Resultado real: backend en 19 s y frontend en 25 s. Un test roto a propósito dejó el job del frontend en rojo
y el del backend siguió en verde; `git revert` lo devolvió a verde.

## 3. Conceptos

### Integración continua (CI)
Comprobar automáticamente cada cambio en un entorno limpio. Detecta el típico "en mi equipo funciona":
máquina nueva, versiones fijadas, sin archivos locales.

### Workflow, job, step
| Concepto | Qué es |
|---|---|
| Workflow | Un archivo YAML que se dispara por un evento. |
| Job | Un conjunto de pasos que corre en una máquina; entre jobs no se comparte nada salvo que lo indiques. |
| Step | Un paso: `uses:` (acción reutilizable) o `run:` (comando). |

### Caché
`cache: maven` y `cache: npm` guardan las dependencias entre ejecuciones. La clave sale del `pom.xml` o del
`package-lock.json`: si no cambian, no se descarga de nuevo.

### `npm ci` frente a `npm install`
`npm ci` instala exactamente lo que dice `package-lock.json` y falla si no coincide con `package.json`; es
reproducible. `npm install` puede modificar el *lock*.

### Mínimo privilegio y concurrencia
`permissions: contents: read` limita lo que el workflow puede hacer con el token de GitHub.
`concurrency` con `cancel-in-progress` evita gastar minutos en una ejecución ya obsoleta.

### Ruleset y checks obligatorios
Un check solo protege si es obligatorio. Para que siempre exista el resultado, el workflow **no** filtra por
rutas: corre en todos los PR, también en los de solo documentación.

### Deshacer lo ya subido
`git revert` crea un commit que invierte otro; no reescribe la historia compartida (a diferencia de
`git reset` + `push --force`).

*Examen Cloud Practitioner:* en AWS sería **CodePipeline** (la canalización) con **CodeBuild** (compilar y
probar). Mismo modelo: un disparador, un entorno efímero y comandos.

## 4. Comandos usados

| Comando | Qué hace |
|---|---|
| `gh pr checks` | Muestra el estado de los checks del PR actual. |
| `git revert --no-edit HEAD` | Crea un commit que deshace el último, con el mensaje por defecto. |
| `gh api repos/<dueño>/<repo>/rulesets` | Consulta los rulesets del repo (lectura). |

Git:
- [x] `git revert` explicado en el paso del fallo a propósito.
- [ ] `git switch main`, `git pull`, `git switch -c docs/ci-note`, y luego `git add docs`, commit, push y PR.

## 5. Mini reto (15-30 min): badge de CI en el README

Un trozo real de la tarea 1.4 (README del portafolio): mostrar el estado del CI en el README.

Pistas:
- En GitHub, **Actions → CI → ⋯ → Create status badge** genera el Markdown.
- Pégalo bajo el título de `README.md`, apuntando a la rama `main`.
- Comprueba que se vea **passing** en la vista del README en GitHub.
- Commit sugerido: `docs: add CI status badge to the README`.

## 6. Preguntas de entrevista

**1. ¿Qué diferencia hay entre integración continua y entrega continua?**
> La CI construye y prueba cada cambio automáticamente para detectar errores pronto. La entrega continua va
> más allá: deja cada cambio aprobado listo para desplegar, y el despliegue continuo lo despliega solo.

**2. ¿Por qué un check de CI no basta si no es obligatorio?**
> Porque se puede integrar un cambio con el check en rojo, o sin esperar a que termine. Marcarlo como
> obligatorio en la protección de la rama convierte el aviso en una regla.

**3. ¿Por qué se usa `npm ci` en CI y no `npm install`?**
> Porque es reproducible: instala exactamente las versiones del `package-lock.json`, es más rápido y falla
> si el *lock* y el `package.json` no coinciden, en lugar de modificar silenciosamente las dependencias.
