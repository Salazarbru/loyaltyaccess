# Issue: Identificar cliente en mostrador (RF8)

## Incluido

- `GET /api/negocios/{id}/clientes/buscar?q=...` busca QR, código corto o teléfono.
- La consulta se limita al `negocioId`; respuesta mínima `nombre`, `saldo`, `nivel`.
- 404 si no existe en ese negocio, 400 si el dato no es válido y 403 si el token de operador no autoriza el negocio.
- Índices de teléfono y código corto, más claves únicas de QR y código corto por negocio.
- Vista `/mostrador.html` con entrada manual y cámara (`html5-qrcode` desde CDN).

## Dependencias pendientes

**B10 aún no está implementado en la copia suministrada.** Se agregó la entidad provisional `TarjetaCliente` para que el flujo pueda integrarse. Cuando B10 defina su modelo, adaptar `TarjetaCliente` y su repositorio para reutilizar las tarjetas oficiales; NO crear ambas tablas en producción.

**B05 aún no está implementado en la copia suministrada.** El endpoint falla cerrado (403) si no se configuran tokens. Para una prueba local, establecer la variable de entorno `LOYALTY_OPERADOR_TOKENS` como `1=una-clave-aleatoria-de-mas-de-16-caracteres;2=otra-clave-aleatoria-larga`. El operador solo puede consultar el ID al que corresponde su clave. Migrar esta validación a la sesión/rol y pertenencia al negocio de B05 antes de producción.

No guardar tokens en Git, capturas ni en almacenamiento del navegador. Usar HTTPS (también necesario para cámara en celular); la página de demostración solicita el token en cada carga.

## Prueba manual

1. Tener PostgreSQL configurado como en `application.properties` y ejecutar el proyecto con Java 21.
2. Configurar `LOYALTY_OPERADOR_TOKENS` en el entorno del servidor (no en el repositorio).
3. Crear datos de prueba en la tabla `tarjetas_cliente` (o esperar a B10): `negocio_id`, `nombre`, `telefono` solo dígitos, `codigo_qr` token aleatorio, `codigo_corto` MAYÚSCULAS, `saldo`, `nivel`.
4. Visitar `/mostrador.html`, poner ID del negocio y su token y buscar cada identificador del mismo cliente.
5. Cambiar el negocio por otro sin cambiar el token: debe dar 403; probar teléfono inexistente: 404.
6. En celular usar HTTPS para habilitar la cámara; el dispositivo necesita conexión al CDN.

Ejemplo de petición:

```bash
curl -H "X-Operador-Token: <token-de-prueba>" 'http://localhost:8080/api/negocios/1/clientes/buscar?q=ABC123'
```

## Limitaciones de verificación

- El requisito de latencia inferior a 2 segundos requiere medir el sistema desplegado con datos reales; los índices ayudan, pero no garantizan el tiempo.
- No se ha ejecutado compilación ni pruebas automáticas en este entorno: no hay Maven disponible ni base PostgreSQL configurada.
