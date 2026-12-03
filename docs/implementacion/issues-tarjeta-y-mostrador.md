# Implementación integrada — B11 + tarjeta pública + mostrador

## Archivos y endpoints

| Issue | URL / API | Estado en esta copia |
|---|---|---|
| Identificar cliente (B11) | `GET /api/negocios/{id}/clientes/buscar?q=...` | Consulta real a BD por QR, código o teléfono, acotada por negocio |
| Tarjeta digital | `GET /tarjeta/{codigoCorto}` y `GET /api/tarjetas/{codigoCorto}` | HTML responsive, QR en navegador, saldo y premios desde BD; 404 amigable |
| Mostrador | `/mostrador.html` | Login provisional, búsqueda/lector QR, compra y canje en dos pasos |
| Login provisional | `POST /api/operador/acceso` | Verifica hash PBKDF2 configurado en variables de entorno; token en memoria (4 h) |
| Comprar | `POST /api/negocios/{id}/compras` | Persiste puntos/sellos, movimiento y clave de idempotencia en transacción |
| Canjear | `POST /api/negocios/{id}/canjes` | Exige saldo y nivel; descuenta y registra el movimiento |
| Premios para operador | `GET /api/negocios/{id}/premios/canjeables?q=...` | Solo premios canjeables de ese negocio/cliente |

**Importante:** el RAR base todavía NO trae B05, B07, B10, B17, B19 ni B20. Se añadieron **adaptadores de prueba** (`AutenticacionProvisionalService`, `ProgramaLealtad`, `PremioLealtad`, `MovimientoLealtad`) para poder conectar el frontend y probar sus contratos. No deben convivir como modelos duplicados con las implementaciones finales del equipo. Sustituirlos antes de desplegar a usuarios reales.

## Configuración local

1. Java 21, PostgreSQL accesible y variables `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`, tal como exige el `application.properties` existente.
2. Genera hashes para tu PIN de cajero y clave de dueño **sin teclearlos en comandos**:

   ```bash
   python scripts/generar_hash.py
   ```

   Ejecuta dos veces, copiando cada hash resultante. Por ejemplo, en Git Bash configura (reemplaza los textos de muestra por hashes reales):

   ```bash
   export LOYALTY_AUTH_CAJEROS='1=pbkdf2$250000$SALTALEATORIA$HASHREAL'
   export LOYALTY_AUTH_DUENOS='1|dueno@ejemplo.com=pbkdf2$250000$SALTALEATORIA$HASHREAL'
   ```

   El ID `1` es el negocio de prueba. No guardes PIN, clave ni hashes en Git. No se crean usuarios automáticamente: solo se verifican estas credenciales temporales. Las cuentas definitivas pertenecen a B05.
3. Inicia con `./mvnw spring-boot:run` (Windows Git Bash) cuando la BD y Java estén disponibles. Si el servidor ya tiene tablas creadas por B10/B17, **no ejecutar ddl-auto=update sin revisar migraciones**.
4. Con la app iniciada, inserta datos de prueba **solo en una BD de desarrollo**. Ejemplo; después de que JPA haya creado las tablas:

   ```sql
   INSERT INTO programas_lealtad (negocio_id, nombre_negocio, nombre_programa, tipo, pesos_por_punto, suspendido)
   VALUES (1, 'Cafeteria Demo', 'Cliente frecuente', 'PUNTOS', 10.00, false);

   INSERT INTO tarjetas_cliente (negocio_id, nombre, telefono, codigo_qr, codigo_corto, saldo, nivel)
   VALUES (1, 'Ana Demo', '529991234567', 'token-qr-unico-de-ejemplo', 'DEMO12345678', 0, 'Inicial');

   INSERT INTO premios_lealtad (negocio_id, nombre, costo, nivel_minimo, activo)
   VALUES (1, 'Cafe gratis', 5, NULL, true), (1, 'Postre gratis', 15, NULL, true);
   ```

   **Solo demostración:** B10 debe generar `codigo_qr` y `codigo_corto` mediante un generador criptográficamente seguro. El código corto ha de ser globalmente único porque `/tarjeta/{codigoCorto}` no contiene negocioId. Recomendar códigos de al menos 12 caracteres aleatorios y protección contra intentos masivos de adivinarlos.
5. Abre `/tarjeta/DEMO12345678` (cliente) o `/mostrador.html` (cajero/dueño). En mostrador: negocio `1`, PIN o credenciales configuradas, búsqueda por `DEMO12345678`, `token-qr-unico-de-ejemplo` o `+52 999 123 4567`. Prueba compra $50: con 1 punto por $10 debe sumar **5 puntos**. El primer premio cuesta 5; podrás canjearlo y ver saldo 0 al recargar tarjeta.

## Contratos JSON

Login: `POST /api/operador/acceso` con `{"negocioId":1,"tipo":"CAJERO","correo":null,"secreto":"PIN"}`; devuelve `{"token":"..."}`. La web guarda el token **solo en memoria** y lo envía en `X-Operador-Token`. Recargar obliga a iniciar sesión otra vez; una sesión cerrada queda invalidada. El antiguo `LOYALTY_OPERADOR_TOKENS` de B11 sigue disponible únicamente para pruebas de API manuales.

Compra: `POST /api/negocios/1/compras` con cabeceras `X-Operador-Token`, `Idempotency-Key` y `Content-Type: application/json` y cuerpo `{"consulta":"DEMO12345678","monto":50.00}`.

Canje: `POST /api/negocios/1/canjes` con mismas cabeceras y cuerpo `{"consulta":"DEMO12345678","premioId":1}` (ajustar ID de premio a la BD).

La clave `Idempotency-Key` debe ser **nueva en cada operación** y repetirse al reintentar *la misma* operación. La tabla `movimientos_lealtad` tiene restricción única por negocio y clave. Para operaciones simultáneas sobre una tarjeta hay bloqueo de fila (`PESSIMISTIC_WRITE`). Si el negocio está suspendido, compra/canje responde **423**. Errores comunes dan JSON `{"mensaje":"..."}`.

## Qué queda pendiente de integración con el equipo

- **B05:** sustituir hashes y sesiones en memoria por el login/sesión oficial con permisos de cajero y dueño. El sistema temporal no sirve para producción multiinstancia; falta integrar políticas completas de autenticación, auditar al operador, configuración/rotación de credenciales y protección ante abuso.
- **B07:** `ProgramaLealtad.suspendido` es un sustituto temporal del estado oficial del negocio.
- **B10:** `TarjetaCliente` es provisional. Reutilizar la entidad/tabla oficial y adaptar `TarjetaClienteRepository` sin duplicar registros.
- **B17:** cálculo provisional `floor(monto / pesosPorPunto)` en puntos y `1 sello` por compra. Sustituir por reglas reales de programa (promociones, visitas mínimas, límites, cambios de nivel).
- **B19:** sustituir el modelo de movimientos y el algoritmo de canje por el servicio oficial preservando transacciones e idempotencia.
- **B20:** premios y niveles provisionales (`Inicial`, `Bronce`, `Plata`, `Oro`) deben leerse del sistema oficial. Los premios mostrados se calculan desde la misma base que canjes.
- **RNF7:** no se ha demostrado que responda en menos de dos segundos; medir identificación, compra, canje y tarjeta con DB/despliegue reales y latencia móvil.
- **RNF14:** HTML con `viewport` y diseño de ancho móvil, pero falta validación visual real a 360 px y prueba de cámara en HTTPS sobre celular físico.
- **Privacidad:** el enlace público funciona como una credencial de posesión. No comparte teléfono ni datos administrativos; requiere código corto no predecible y medidas anti-enumeración/abuso antes de producción.

## Pruebas sugeridas

- `./mvnw test` con las variables de BD configuradas. Los tests nuevos cubren tarjeta 404/saldo/premio, compra $50, falta de saldo, suspensión, idempotencia de repetición de compra, login temporal y separación entre negocios.
- Para B11 existen los tests anteriores de búsqueda por teléfono/código/QR y rechazo de tokens de otro negocio.
- En navegador: probar botón QR con HTTPS y permiso de cámara, fallo de red durante compra, doble clic, recarga de tarjeta tras una operación y sesión ausente.

**Estado de verificación de la entrega generada:** HTML/JavaScript validado a nivel de sintaxis, generador PBKDF2 compilado y revisado. No se han podido ejecutar la suite Maven ni pruebas con PostgreSQL real en este entorno; las integraciones y el objetivo de 2 segundos permanecen sin certificar.
