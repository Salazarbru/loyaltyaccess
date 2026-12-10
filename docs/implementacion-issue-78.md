# Implementación del issue #78 — Programa de lealtad

## Qué incluye

- `ProgramaLealtad` con nombre, vigencia, intervalo mínimo entre visitas, tipo de acumulación y configuración de regla.
- `TipoAcumulacion`: `PUNTOS` o `SELLOS`.
- Strategy `ReglaAcumulacion`, implementada por `ReglaPorMonto` y `ReglaPorVisita`.
- Cálculo monetario con `BigDecimal`, redondeo hacia abajo y tope por compra.
- DTOs validados y endpoints para consultar y crear/actualizar el programa.
- Pruebas unitarias para ambas estrategias, límites y selección de regla.

## Endpoints

`PUT /api/negocios/{negocioId}/programa-lealtad` crea o actualiza el programa del negocio.

`GET /api/negocios/{negocioId}/programa-lealtad` consulta la configuración.

Ejemplo de puntos:

```json
{
  "nombre": "Club de puntos",
  "vigenciaMeses": 12,
  "intervaloMinVisitas": 1,
  "tipo": "PUNTOS",
  "negocioId": 7,
  "montoPorPunto": 10.00,
  "topePorCompra": 100
}
```

Ejemplo de sellos:

```json
{
  "nombre": "Tarjeta de sellos",
  "vigenciaMeses": 12,
  "intervaloMinVisitas": 1,
  "tipo": "SELLOS",
  "negocioId": 7,
  "sellosPorVisita": 1,
  "metaSellos": 10
}
```

Con `montoPorPunto = 10.00`, una compra de `$50.00` genera 5 puntos. Los valores de configuración deben ser positivos; una petición inválida devuelve HTTP 400.

## Integración pendiente con issues relacionados

1. **Issue #76 (Negocio):** actualmente `ProgramaLealtad` guarda `negocioId` como FK lógica escalar y aplica unicidad por negocio. Cuando se integre `Negocio`, sustituirlo por la relación JPA `@OneToOne` y validar que el negocio exista.
2. **Issue #75 (autenticación):** el controlador contiene un TODO explícito. Antes de desplegar o integrar a producción, proteger `PUT` y `GET` con autorización y comprobar que el dueño autenticado administra el negocio solicitado. No considerar este endpoint seguro hasta integrar esa autorización.
3. **Compras y tarjetas:** `Compra` y `TarjetaLealtad` aquí son modelos mínimos para el contrato de Strategy. Deben reconciliarse con las entidades persistentes que implemente el equipo.
4. **Historial:** el resultado calculado al registrar una compra debe guardarse como movimiento inmutable. Cambiar la regla solo afecta compras nuevas; no se deben recalcular movimientos históricos.

## Pruebas

Ejecutar con `./mvnw test` desde la raíz del proyecto. En el entorno de preparación no fue posible descargar Maven/dependencias, por lo que las pruebas están escritas pero requieren ejecución local antes de aprobar el PR.
