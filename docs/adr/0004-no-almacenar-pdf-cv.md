# ADR-0004: No almacenar el PDF del CV, solo texto, fragmentos y embeddings

- **Estado:** Aceptado
- **Fecha:** 2026-11-27

## Contexto
El CV contiene datos personales (nombre, teléfono, dirección). Render Free tiene disco efímero y Neon Free
~1 GB de almacenamiento. El análisis solo necesita el texto y sus vectores.

## Decisión
El PDF se procesa **en memoria** al subirlo (máx. 2 MB): se extrae el texto, se divide en fragmentos y se
generan embeddings. Se guardan el texto, los fragmentos y los vectores; **el archivo original se descarta**.
El usuario puede borrar su CV (y todos sus vectores) cuando quiera.

## Alternativas consideradas
- **Guardar el PDF en la BD (bytea):** consume la cuota de Neon y aumenta el riesgo de privacidad.
- **Guardar en S3 / almacenamiento de objetos:** coste y complejidad extra que el MVP no necesita.

## Consecuencias
- ✅ Menos datos sensibles, menos almacenamiento, sin dependencia del disco del servidor.
- ⚠️ No se puede "descargar el CV original"; si cambia el algoritmo de chunking, el usuario debe volver a subirlo
  (o re-procesamos a partir del texto guardado).
