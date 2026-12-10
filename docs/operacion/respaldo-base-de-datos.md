# Respaldo y restauración de la base de datos

**Alcance:** RNF20. La base de datos (Supabase, PostgreSQL) guarda clientes, negocios, programas, premios y movimientos.

## Qué respaldar
- Las tablas de la aplicación: `usuarios`, `negocios`, `programas_lealtad`, `tarjetas_cliente`, `premios_lealtad`, `movimientos_lealtad`.
- Los movimientos son el historial de saldos. Son la parte que más importa.

## Respaldos automáticos
Supabase hace respaldos automáticos según el plan contratado. Revisa en el panel del proyecto (**Database → Backups**) si tu plan los incluye y cuál es su retención.

## Respaldo manual (exportación)
Requiere `pg_dump` (PostgreSQL 15 o superior). Usa la **cadena de conexión tipo `psql`** que aparece en el panel de Supabase (**Connect**). No es la URL `jdbc:` de la aplicación.

```bash
pg_dump "<cadena-de-conexion-psql>" --format=custom --no-owner --file=respaldo-$(date +%Y%m%d).dump
```

Guarda el archivo `.dump` en un lugar privado (no en el repositorio). Contiene datos personales de clientes (RNF2).

## Restauración
Restaura solo en un proyecto de prueba primero.

```bash
pg_restore --clean --if-exists --no-owner --dbname="<cadena-de-conexion-psql>" respaldo-AAAAMMDD.dump
```

`--clean` borra los objetos existentes antes de recrearlos. Úsalo solo sobre la base que quieres reemplazar.

## Verificación después de restaurar
1. Arranca la aplicación con `scripts/ejecutar.sh`.
2. Consulta `GET /api/negocios/{id}/movimientos` de un negocio conocido y compara el número de movimientos con el del respaldo.
3. Revisa que el saldo de una tarjeta coincida con la suma de sus movimientos.

## Frecuencia recomendada
- Antes de cada entrega y antes de cualquier cambio de esquema.
- Después de cargar datos reales de clientes.

## Acceso
Quién puede exportar o restaurar: quien tenga acceso al proyecto de Supabase. Las credenciales se comparten solo por un gestor de contraseñas, nunca por GitHub ni por el chat.

## Registro de respaldos

| Fecha | Archivo | Tamaño | Resultado |
|---|---|---|---|
| 2026-12-03 10:31 | `loyaltyaccess-20261203-1030.dump` | 305 KB | Exportación correcta con `pg_dump` 19.0 (servidor PostgreSQL 17). `pg_restore --list` lee el archivo: 41 tablas con datos; en `public` solo `usuarios`. |

- El archivo se guarda fuera del repositorio, con permisos solo para su dueño. Contiene datos de autenticación de Supabase: no se comparte.
- **Restauración: no probada.** Restaurar sobre la base compartida la sobrescribiría. Para probarla se necesita un proyecto de Supabase separado.
- Las tablas de la aplicación (`negocios`, `tarjetas_cliente`, etc.) aún no existen en la base en el momento del respaldo: se crean en el primer arranque de la aplicación.

