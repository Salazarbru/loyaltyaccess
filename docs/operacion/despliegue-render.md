# Despliegue en Render

**Alcance:** B16 (#86). La aplicación se despliega como servicio web con Docker en Render, con la base de datos de Supabase.

## Archivos del repositorio
- `Dockerfile`: compila el JAR con el Maven Wrapper y lo ejecuta con Java 21.
- `render.yaml`: blueprint del servicio. No contiene secretos.
- `.dockerignore`: excluye `target/`, `docs/` y `scripts/` de la imagen.

La aplicación lee el puerto de la variable `PORT` (ya configurado en `application.properties`), así que Render puede asignarlo.

## Variables de entorno (solo en el panel de Render)
Se llenan en **Environment** del servicio. Nunca van en el repositorio ni en el chat.

| Variable | Qué contiene |
|---|---|
| `SUPABASE_DB_URL` | `jdbc:postgresql://<host>:5432/postgres` |
| `SUPABASE_DB_USER` | Usuario de la base de datos |
| `SUPABASE_DB_PASSWORD` | Contraseña de la base de datos |
| `LOYALTY_AUTH_ADMIN` | Hash PBKDF2 de la clave del administrador de la plataforma |
| `LOYALTY_AUTH_DUENOS` | Lista `negocioId|correo=hash;...` de dueños |

Los hashes se generan con `HashCredencial.crear(...)`; no se guardan contraseñas en texto plano.

## Pasos
1. En Render: **New → Blueprint** y elige el repositorio `Salazarbru/loyaltyaccess`, rama `feature/despliegue-render` (o `entrega-3` cuando se fusione).
2. Render lee `render.yaml` y pide los cinco valores de la tabla. Llénalos.
3. Espera a que termine el build. El primer arranque crea las tablas que falten en la base (`ddl-auto=update`).
4. Verifica: abre `https://<servicio>.onrender.com/dueno.html` y `/admin.html`, y entra con la cuenta de administrador.

## Notas
- El plan **free** de Render duerme el servicio tras 15 minutos sin tráfico. La primera petición tarda en responder.
- Las sesiones están en memoria: un reinicio del servicio obliga a volver a entrar.
- Si el despliegue apunta a la base compartida de Supabase, cualquier cambio de esquema afecta a todo el equipo. Hacer respaldo antes (ver `respaldo-base-de-datos.md`).

## Estado
- Build del JAR: verificado localmente (`mvnw package`).
- Arranque del JAR con perfil `local`: verificado (página 200, login sin configuración responde 401).
- Despliegue en Render: **verificado**. URL: https://loyaltyaccess.onrender.com. `/dueno.html` y `/admin.html` responden 200; `/api/operador/acceso` responde 405 con GET (solo acepta POST); `/` responde 404 porque no hay página de inicio.
- Login de administrador y dueño en Render: **verificado** (HTTP 200 con las credenciales configuradas en `LOYALTY_AUTH_ADMIN` y `LOYALTY_AUTH_DUENOS`).
- Imagen Docker: no construida en este equipo (Docker no está instalado); el build lo hizo Render.

## Problemas encontrados y cómo se resolvieron
- **`Unable to determine Dialect`**: no es el error real. Busca `FATAL` en los logs; el error real está ahí.
- **`'url' must start with "jdbc"`**: `SUPABASE_DB_URL` debe empezar con `jdbc:postgresql://`.
- **`FATAL: (ENOTFOUND) tenant/user ...`**: credenciales que no coinciden con el pooler. Revisar usuario y contraseña en Render, sin espacios ni saltos de línea (los campos de Render son cajas de texto de varias líneas). Si persiste, cambiar la contraseña en Supabase y volver a escribirla.
- **Dirección directa de Supabase (`db.<proyecto>.supabase.co`)**: no alcanzable desde Render (IPv6). Usar el host del **Session pooler**.
