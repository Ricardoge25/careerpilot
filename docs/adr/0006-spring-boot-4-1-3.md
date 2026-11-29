# ADR-0006: Spring Boot 4.1.3 en lugar de 4.2.0

- **Estado:** Aceptado
- **Fecha:** 2026-11-28

## Contexto
Spring Initializer ofrece por defecto Spring Boot 4.2.0, pero el proyecto necesita Spring AI 2.0.x para la capa de IA (v0.4 en adelante). Spring Ai. 2.0.x solo soporta Spring Boot 4.0 y 4.1. Si empezamos con la 4.2, tendríamos que bajar de versión más adelante, con la app ya construida.

## Decisión
- Usar **Spring Boot 4.1.3:** (última 4.1.x disponible) con JAVA 21 y empaquetado Maven.
- Subir a la 4.2 solo cuando Spring AI la soporte oficialmente, y registrarlo en un ADR nuevo.

## Alternativas consideradas
- **Spring Boot 4.2.0:** es la más reciente, pero es incompatible con Spring A 2.0.x
- **Spring Boot 3.5.x:** estable, pero es la generación anterior y Spring AI 2.0 exige Boot 4.1 o superior.
  Aprender una versión que ya queda atrás no ayuda al portafolio.

## Consecuencias
- ✅ Spring AI 2.0.x funcionará sin parches ni versiones forzadas.
- ✅ Seguimos en la generación actual de Spring, con Jakarta EE 11 y los nuevos starters (`webmvc`).
- ⚠️ No tendremos las novedades de la 4.2 hasta que Spring AI la soporte.
- ⚠️ El `pom.xml` fija 4.1.3 en `spring-boot-starter-parent`; las actualizaciones de parche (4.1.x) sí conviene aplicarlas.