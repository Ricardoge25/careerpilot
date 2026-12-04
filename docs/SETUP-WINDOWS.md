# Instalación del entorno en Windows 11

Guía para tu equipo (Lenovo S145: i5-8265U, sin GPU dedicada, ~20 GB RAM). Usamos **winget**, el gestor de
paquetes oficial de Windows: instala programas desde la terminal y luego se actualizan con un solo comando.

> Abre **PowerShell** (no hace falta como administrador salvo que winget lo pida). Después de instalar algo,
> **cierra y vuelve a abrir la terminal** para que se recargue el `PATH` (la lista de carpetas donde Windows
> busca los ejecutables).

## Estado detectado el 2026-11-27

> **Regla de oro: CareerPilot no debe romper tus otros proyectos.** Nada se desinstala: las versiones
> **conviven** y cada proyecto declara la suya (JDK por proyecto en IntelliJ, `JAVA_HOME`, `.nvmrc` con `fnm`).

| Herramienta | Estado | Acción |
|---|---|---|
| Git 2.42 | Instalado (viejo) | Actualizar (compatible hacia atrás) |
| Java 8, JDK 20, Java 24 (Oracle) | Instalados; los pueden usar otros proyectos | **Conservarlos**. Instalar Temurin 21 al lado ✅ (hecho) |
| Node 22.15 (instalador oficial) | Instalado | Conservarlo e instalar **fnm** para tener Node 22 y 24 a la vez |
| Angular CLI 19 (global) | Instalado | No tocarlo; CareerPilot usará el CLI 22 local del proyecto |
| Docker Desktop 28.5 + WSL2 | Instalado | Solo verificar y limitar memoria |
| VS Code | Instalado | Añadir extensiones |
| IntelliJ IDEA | Instalado | Configurar el JDK 21 |
| Ollama, GitHub CLI, Bruno | Faltan | Instalar |

---

## 1. JDK 21 (Eclipse Temurin)

**Qué es:** el *Java Development Kit*: compilador (`javac`), máquina virtual (`java`) y herramientas.
**Por qué 21:** es LTS (*Long Term Support*, parches durante años) y es la versión fijada del proyecto.
Temurin es la distribución gratuita y abierta de la fundación Eclipse.

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e
```

### Cómo conviven varios JDK (no desinstales nada)

En Windows hay **dos formas** de elegir qué Java se usa, y conviene distinguirlas:

| Mecanismo | Quién lo usa | Valor en tu equipo |
|---|---|---|
| `JAVA_HOME` (variable de entorno) | Maven/`mvnw`, Gradle, Spring Boot, muchas herramientas | Temurin 21 ✅ (lo configuró el instalador) |
| `PATH` → comando `java` en la terminal | Lo que escribes a mano: `java -version`, `java -jar` | Java 24 de Oracle (su carpeta `Oracle\Java\javapath` va primero) |
| SDK del proyecto en IntelliJ | IntelliJ al compilar/ejecutar ese proyecto | Se elige **por proyecto** |

Para CareerPilot basta con que `JAVA_HOME` apunte al 21, porque siempre compilaremos con `mvnw`. Que `java`
en la terminal diga 24 **no es un problema** y deja tus otros proyectos como estaban.

Verifica `JAVA_HOME`:

```powershell
& "$env:JAVA_HOME\bin\java" -version
```

✅ Deberías ver `openjdk version "21.0.x"` y `Temurin-21.0.x`.

### Usar otra versión solo en una terminal (sin cambiar nada global)

Si un proyecto viejo necesita, por ejemplo, el JDK 20 o el 24 al compilar desde la terminal, cámbialo **solo
en esa ventana** (al cerrarla, todo vuelve a la normalidad):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-20"; $env:Path = "$env:JAVA_HOME\bin;$env:Path"; java -version
```

Y al revés, para que `java` use el 21 en la terminal actual:

```powershell
$env:Path = "$env:JAVA_HOME\bin;$env:Path"; java -version
```

> En el `pom.xml` de CareerPilot fijaremos `<java.version>21</java.version>`, y la CI y Docker usarán
> siempre Java 21, sin importar lo que tengas instalado en tu PC.

> Si `JAVA_HOME` no estuviera configurada, este comando la fija para tu usuario:
> `$jdk = (Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Directory | Where-Object Name -like "jdk-21*" | Select-Object -First 1).FullName; [Environment]::SetEnvironmentVariable("JAVA_HOME", $jdk, "User"); $jdk`
>
> ⚠️ Esto también afecta a tus otros proyectos Maven/Gradle desde la terminal; si alguno falla, usa el
> truco de "solo en una terminal" de arriba.

**Maven:** no lo instales. Cada proyecto trae el *Maven Wrapper* (`mvnw.cmd`), que descarga la versión exacta de
Maven que el proyecto necesita. Así todos (tú, CI, Docker) usan la misma.

## 2. Git (actualizar) y GitHub CLI

**Git:** control de versiones; guarda el historial de cambios del código.
**GitHub CLI (`gh`):** maneja GitHub desde la terminal (crear el repo, abrir PRs, ver la CI).

```powershell
winget upgrade --id Git.Git -e
```

```powershell
winget install --id GitHub.cli -e
```

Configura tu identidad (aparece en cada commit; usa el email de tu cuenta de GitHub):

```powershell
git config --global user.name "Tu Nombre"
```

```powershell
git config --global user.email "tu-email@ejemplo.com"
```

```powershell
git config --global init.defaultBranch main
```

Inicia sesión en GitHub (abre el navegador; tú introduces tus credenciales allí):

```powershell
gh auth login
```

✅ Verifica: `git --version` → `2.5x` o superior; `gh auth status` → `Logged in to github.com`.

## 3. Node.js con fnm (varias versiones a la vez) y Angular CLI 22

**Node.js:** ejecuta JavaScript fuera del navegador; lo necesitan las herramientas de Angular.
**npm:** viene con Node; instala librerías. **Angular CLI (`ng`):** genera proyectos y componentes, compila y
sirve la app.

**Problema:** Angular 22 necesita Node 24 (o un 22 muy reciente), pero tus proyectos Angular 19 no soportan
oficialmente Node 24. **Solución:** **fnm** (*Fast Node Manager*), que instala varias versiones de Node y
cambia automáticamente según el archivo `.nvmrc` de cada proyecto. Tu Node 22.15 actual no se toca.

### 3.1 Instalar fnm

```powershell
winget install --id Schniz.fnm -e
```

Haz que fnm se active en cada terminal nueva añadiendo una línea a tu perfil de PowerShell (`$PROFILE` es un
script que PowerShell ejecuta al abrirse):

```powershell
if (-not (Test-Path $PROFILE)) { New-Item -ItemType File -Path $PROFILE -Force | Out-Null }; Add-Content -Path $PROFILE -Value 'fnm env --use-on-cd --shell powershell | Out-String | Invoke-Expression'
```

`--use-on-cd` significa: "cada vez que entres a una carpeta con `.nvmrc`, cambia a esa versión de Node".

> Si PowerShell muestra un error de *execution policy* al abrirse, ejecuta una vez:
> `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` (permite scripts locales y los firmados de internet).

Cierra y abre la terminal.

### 3.2 Instalar las versiones de Node

```powershell
fnm install 22
```

```powershell
fnm install 24
```

Deja la 22 como predeterminada (la que usarán tus proyectos viejos que no tengan `.nvmrc`):

```powershell
fnm default 22
```

```powershell
fnm list
```

✅ Debes ver `v22.x` (marcada como `default`) y `v24.x`.

### 3.3 Cómo se usa en la práctica

- En la carpeta `frontend/` de CareerPilot crearemos un `.nvmrc` con `24` (tarea 0.1.7). Al hacer `cd frontend`,
  fnm cambia a Node 24 solo.
- En tus otros proyectos sigue funcionando Node 22. Si alguno necesita otra versión, crea un `.nvmrc` allí con
  esa versión, o corre `fnm use 22` a mano.
- Comprueba qué versión estás usando: `node -v`.

### 3.4 Angular CLI

**No hace falta actualizar el CLI global.** Dentro de un proyecto Angular, `ng` usa siempre la versión de su
`node_modules`. Para *crear* el proyecto CareerPilot usaremos `npx`, que descarga el CLI 22 solo para ese
comando (tarea 0.1.7):

```powershell
npx @angular/cli@22 version
```

✅ Debe mostrar `Angular CLI: 22.x` y `Node: 24.x` (si estás en una carpeta con Node 24 activo, p. ej. tras
`fnm use 24`).

> Ojo: con fnm, los paquetes globales de npm (`npm install -g ...`) se instalan **por versión de Node**. Si
> instalas algo global en la 24, no aparecerá en la 22, y al revés.

## 4. Docker Desktop (ya instalado)

**Qué es:** ejecuta *contenedores*: paquetes que llevan la app y todo lo que necesita. Lo usaremos para
PostgreSQL + pgvector en local, para empaquetar el backend y para Testcontainers.

```powershell
docker run --rm hello-world
```

✅ Debes ver `Hello from Docker!`.

Limita la memoria que WSL2 puede usar (si no, puede quedarse con mucha RAM y competir con Ollama e IntelliJ).
Crea el archivo `C:\Users\<tu-usuario>\.wslconfig` con:

```ini
[wsl2]
memory=6GB
processors=4
```

Aplícalo:

```powershell
wsl --shutdown
```

Y vuelve a abrir Docker Desktop.

## 5. Ollama (IA local)

**Qué es:** ejecuta modelos de lenguaje en tu equipo, gratis y sin internet. En tu laptop sin GPU corre en
CPU, así que usaremos modelos pequeños (respuestas de 10-60 s). Para calidad real usaremos Gemini con el
perfil `gemini` (ADR-0002).

```powershell
winget install --id Ollama.Ollama -e
```

Descarga los modelos (≈2 GB y ≈300 MB):

```powershell
ollama pull qwen2.5:3b
```

```powershell
ollama pull nomic-embed-text
```

Prueba:

```powershell
ollama run qwen2.5:3b "Resume en una frase qué es Spring Boot"
```

✅ `ollama list` muestra ambos modelos y la prueba responde en español.

| Modelo | Uso | Por qué |
|---|---|---|
| `qwen2.5:3b` | Chat y extracción JSON | Buen español y JSON para su tamaño; cabe en RAM |
| `nomic-embed-text` | Embeddings (768 dimensiones) | Pequeño, rápido en CPU, estándar en RAG |

## 6. IntelliJ IDEA (ya instalado)

**Qué es:** el IDE para el backend Java (autocompletado, depuración, refactor, soporte de Spring y Maven).

1. Abre IntelliJ → *Help → About* y anota la versión (debería ser 2025.x o 2026.x).
2. *File → Project Structure → SDKs → + → Add JDK* y elige `C:\Program Files\Eclipse Adoptium\jdk-21...`.
3. Cuando generemos el backend (tarea 0.1.4), abriremos `backend/pom.xml` *como proyecto*.

## 7. VS Code (ya instalado) + extensiones

Lo usaremos para el frontend Angular y la documentación.

```powershell
code --install-extension Angular.ng-template
```

```powershell
code --install-extension bradlc.vscode-tailwindcss
```

```powershell
code --install-extension bierner.markdown-mermaid
```

```powershell
code --install-extension EditorConfig.EditorConfig
```

| Extensión | Para qué |
|---|---|
| Angular Language Service | Autocompletado y errores en plantillas Angular |
| Tailwind CSS IntelliSense | Autocompletado de clases Tailwind |
| Markdown Preview Mermaid | Ver los diagramas de `docs/ARCHITECTURE.md` |
| EditorConfig | Respeta el `.editorconfig` del repo (indentación, finales de línea) |

## 8. Bruno (cliente HTTP)

**Qué es:** app para probar la API (enviar `POST /api/auth/login`, guardar el token, etc.). Es gratuita, sin
cuenta, y guarda las colecciones como archivos que podremos versionar en el repo.

```powershell
winget install --id Bruno.Bruno -e
```

## 9. Servidores de lenguaje para los plugins de Claude Code

Los plugins **typescript-lsp** y **jdtls-lsp** que activaste permiten que Claude "entienda" el código como un IDE
(errores de compilación, ir a la definición). Necesitan estos programas:

Instálalo en tu Node **predeterminado** (el que tiene la terminal al abrirse, para que Claude lo encuentre):

```powershell
npm install -g typescript typescript-language-server
```

✅ `typescript-language-server --version` muestra una versión.

### jdtls (servidor de lenguaje Java de Eclipse)

Requiere Java 21+ (`JAVA_HOME`, paso 1) y Python 3.9+ (el lanzador `jdtls` es un script de Python).
Versión instalada: **1.63.0** ([milestones oficiales](https://download.eclipse.org/jdtls/milestones/)).

```powershell
curl.exe -L -o "$env:TEMP\jdtls.tar.gz" https://download.eclipse.org/jdtls/milestones/1.63.0/jdt-language-server-1.63.0-202610191322.tar.gz
```

Compara la huella con la publicada por Eclipse (deben coincidir):

```powershell
curl.exe -sL https://download.eclipse.org/jdtls/milestones/1.63.0/jdt-language-server-1.63.0-202610191322.tar.gz.sha256
```

```powershell
(Get-FileHash "$env:TEMP\jdtls.tar.gz" -Algorithm SHA256).Hash
```

Descomprime y añade `bin` al `PATH` de tu usuario:

```powershell
New-Item -ItemType Directory -Force "$env:LOCALAPPDATA\jdtls"
```

```powershell
tar -xzf "$env:TEMP\jdtls.tar.gz" -C "$env:LOCALAPPDATA\jdtls"
```

```powershell
[Environment]::SetEnvironmentVariable("Path", [Environment]::GetEnvironmentVariable("Path","User").TrimEnd(";") + ";$env:LOCALAPPDATA\jdtls\bin", "User")
```

✅ En una terminal **nueva**, `jdtls --help` muestra `usage: jdtls [-h] ...`. Reinicia la app de Claude para
que el plugin lo encuentre.

## 10. Cuentas gratuitas (crear cuando lleguemos a cada tarea)

| Servicio | Para qué | Cuándo | ⚠️ Evitar cobros |
|---|---|---|---|
| GitHub | Repo público, Actions, GHCR | 0.1.3 | Repo público = Actions sin límite de minutos |
| Render | Backend Docker | 0.1.10 | Elegir plan **Free**; no añadir tarjeta |
| Netlify | Frontend | 0.1.11 | Plan Free; revisar límites de build/ancho de banda |
| Neon | PostgreSQL + pgvector | 0.2.9 | Plan Free no cobra excesos: al llenarse, bloquea escrituras |
| Google AI Studio | API key de Gemini | 0.5.6 | **No activar facturación** (Cloud Billing) en el proyecto |
| AWS | v2 (Terraform) | 2.8 | Crear **AWS Budgets** antes de nada, MFA en root, `terraform destroy` al terminar |

## 11. Más adelante (v2)

- **Terraform** (`winget install --id Hashicorp.Terraform -e`): infraestructura como código.
- **AWS CLI** (`winget install --id Amazon.AWSCLI -e`): manejar AWS desde la terminal.

## Verificación final (todo de una vez)

```powershell
& "$env:JAVA_HOME\bin\java" -version; git --version; gh --version; fnm list; docker --version; ollama list
```

✅ Java 21 por `JAVA_HOME`, Git 2.5x+, `gh` instalado, Node 22 y 24 en fnm, Docker y los dos modelos de Ollama.
