# 13 — Base de datos de producción en Neon (tarea 0.2.9, primera parte)

Rama: `feat/neon-database`. Se adelantó respecto al ROADMAP para que producción tenga base **antes** de
integrar el registro (0.2.4). La tarea queda en curso hasta comprobar registro y login en la URL pública.

## 1. Qué cambió

| Elemento | Para qué sirve |
|---|---|
| Proyecto en Neon (PostgreSQL 17, AWS `us-east-1`) | Base de datos de producción, plan Free sin tarjeta. |
| Render: `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Conexión a Neon. Son secretos: solo viven en Render. |
| Render: se borró `SPRING_AUTOCONFIGURE_EXCLUDE` | Producción vuelve a usar base de datos. |
| `application.yaml` → `spring.datasource.hikari` | Pool pequeño que deja descansar a Neon. |

## 2. Flujo en producción

1. Render arranca el contenedor con las variables de entorno.
2. Spring convierte `SPRING_DATASOURCE_URL` en `spring.datasource.url` (*relaxed binding*).
3. HikariCP abre una conexión cifrada (`sslmode=require`); si Neon estaba apagado, despierta.
4. Flyway ve la base vacía y aplica `V1`. En los siguientes arranques no hace nada.
5. Hibernate valida las entidades y la app queda lista.

## 3. Conceptos

- **Base de datos administrada:** el proveedor mantiene el servidor; tú gestionas esquema y datos.
- **Serverless y *scale to zero*:** cómputo y almacenamiento separados; el cómputo se apaga a los 5 minutos
  sin actividad.
- **CU-hora:** unidad de consumo. El plan Free da 100 al mes por proyecto y 1 GB de almacenamiento.
- **Conexión directa vs. *pooled*:** la dirección con `-pooler` pasa por PgBouncer, que puede romper las
  migraciones. Se usa la directa porque la app ya tiene su pool.
- **Variables de entorno:** la misma imagen sirve para cualquier entorno; solo cambia la configuración
  (principio de las *12-factor apps*).
- **Pool:** `maximum-pool-size: 5`, `minimum-idle: 0`, `idle-timeout: 60000`. A cambio, la primera petición
  tras un rato inactivo tarda algo más.
- *Examen Cloud Practitioner:* el equivalente es **Amazon Aurora Serverless** / **RDS** para la base y
  **AWS Secrets Manager** para las credenciales. En el modelo de responsabilidad compartida, el proveedor
  cuida la infraestructura y tú los datos y accesos.

## 4. Observación: el arranque en Render

En el primer despliegue con base de datos, Spring tardó **80,6 s** en arrancar (con una CPU muy limitada).
Sumado al tiempo en que Render levanta el contenedor, quien llegue con el servidor dormido esperará más de un
minuto. El frontend no corta la petición y muestra el aviso "despertando". Queda pendiente medir el arranque
en frío completo y valorar optimizaciones.

**Primera medida (2026-12-09):** `/api/health` con el servidor dormido respondió en **98,5 s**.

## 5. Mini reto (opcional, 15-30 min)

Mide el arranque en frío: deja la app sin usar más de 15 minutos y cronometra la primera respuesta.

```powershell
curl.exe -s -o NUL -w "%{time_total}`n" https://careerpilot-backend-t71j.onrender.com/api/health
```

Anota el resultado en esta sección y decide si el aviso de la UI (hoy a los 3 s) necesita un texto distinto
para esperas largas.

## 6. Preguntas de entrevista

**1. ¿Cómo gestionas los secretos de una base de datos en producción?**
Fuera del código y de git: variables de entorno del proveedor o un gestor como AWS Secrets Manager, con
permisos mínimos y posibilidad de rotarlos.

**2. ¿Por qué usar un pool de conexiones y cómo eliges su tamaño?**
Abrir una conexión es caro; el pool las reutiliza. El tamaño depende de la concurrencia real y de los límites
de la base; más grande no significa más rápido.

**3. ¿Qué pasa si una migración falla en el despliegue?**
La app no arranca y la plataforma mantiene la versión anterior. Se corrige con un cambio nuevo, sin editar
migraciones ya aplicadas, y conviene que cada migración sea compatible con la versión que sigue funcionando.
