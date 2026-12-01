-- Detecta claves duplicadas antes de crear la restricción.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM movimientos_lealtad
        WHERE clave_idempotencia IS NOT NULL
        GROUP BY negocio_id, clave_idempotencia
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION
            'No se puede crear el indice de idempotencia: existen claves duplicadas en movimientos_lealtad';
    END IF;
END $$;

-- Impide que un negocio registre dos operaciones con la misma clave.
CREATE UNIQUE INDEX IF NOT EXISTS uk_movimientos_negocio_idempotencia
ON movimientos_lealtad (negocio_id, clave_idempotencia)
WHERE clave_idempotencia IS NOT NULL;
