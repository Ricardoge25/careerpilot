# ADR-0002: Proveedor de IA intercambiable (Ollama en dev, Gemini en prod)

- **Estado:** Aceptado
- **Fecha:** 2026-11-27

## Contexto
Presupuesto cero. La laptop de desarrollo no tiene GPU: Ollama funciona, pero solo con modelos pequeños y
lentos. En producción no podemos alojar un LLM (Render Free tiene 512 MB). La capa gratuita de Gemini sirve,
pero tiene límites bajos por minuto y por día.

## Decisión
- Usar **Spring AI 2.0** (`ChatClient`, `EmbeddingModel`) y nuestras propias interfaces de dominio
  (p. ej. `JobPostingExtractor`, `CvEmbedder`) para que el código de negocio no dependa del proveedor.
- Elegir proveedor con **perfiles de Spring**: `dev` → Ollama (`qwen2.5:3b`, `nomic-embed-text`);
  `gemini` → Gemini en local; `prod` → Gemini Flash-Lite.
- Fijar la **dimensión de los embeddings a 768** (nativa de `nomic-embed-text`; el modelo de embeddings de
  Gemini permite reducir su salida a 768). Un cambio de modelo de embeddings obliga a **re-generar** todos los
  vectores: vectores de modelos distintos no son comparables aunque tengan la misma dimensión.
- Proteger la cuota: caché por hash, reintentos con backoff ante 429, timeouts y cuota diaria por usuario.

## Alternativas consideradas
- **Solo Ollama:** imposible en producción gratuita.
- **Solo Gemini:** depende de internet y gasta la cuota diaria también durante el desarrollo y los tests.
- **OpenAI / Anthropic API:** de pago.

## Consecuencias
- ✅ Desarrollo offline y tests sin consumir cuota; producción con mejor calidad.
- ✅ Aprendizaje real de abstracción de proveedores (habilidad clave de un AI Engineer).
- ⚠️ La calidad difiere entre modelos: los evals (v2) deben correrse contra ambos.
- ⚠️ Vectores generados en dev (Ollama) no sirven en prod (Gemini): cada entorno tiene su propia BD.
