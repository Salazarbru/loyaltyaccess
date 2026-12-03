-- Agrega el discriminador sin perder los movimientos existentes.
ALTER TABLE movimientos_lealtad
    ADD COLUMN IF NOT EXISTS tipo_movimiento VARCHAR(31);

-- Todos los registros anteriores permanecen como movimientos históricos.
UPDATE movimientos_lealtad
SET tipo_movimiento = 'LEALTAD'
WHERE tipo_movimiento IS NULL;

ALTER TABLE movimientos_lealtad
    ALTER COLUMN tipo_movimiento SET DEFAULT 'LEALTAD';

ALTER TABLE movimientos_lealtad
    ALTER COLUMN tipo_movimiento SET NOT NULL;

-- Referencia independiente al nuevo catálogo de premios.
ALTER TABLE movimientos_lealtad
    ADD COLUMN IF NOT EXISTS premio_catalogo_id BIGINT;

-- Identidad del usuario que registró el movimiento.
-- Es nullable porque la autenticación provisional no identifica operadores.
ALTER TABLE movimientos_lealtad
    ADD COLUMN IF NOT EXISTS registrado_por_id BIGINT;

-- Relaciones con las tablas correspondientes.
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_mov_canje_premio'
    ) THEN
        ALTER TABLE movimientos_lealtad
            ADD CONSTRAINT fk_mov_canje_premio
            FOREIGN KEY (premio_catalogo_id)
            REFERENCES premios(id);
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_mov_registrado_usuario'
    ) THEN
        ALTER TABLE movimientos_lealtad
            ADD CONSTRAINT fk_mov_registrado_usuario
            FOREIGN KEY (registrado_por_id)
            REFERENCES usuarios(id);
    END IF;
END $$;
