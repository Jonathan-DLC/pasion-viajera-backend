-- Pasarela de pago simulada: datos de cada intento de pago.
-- Solo agrega columnas e índices, así que la API anterior sigue funcionando.
-- Se puede ejecutar más de una vez sin errores.
BEGIN;

ALTER TABLE public.pagos
    ADD COLUMN IF NOT EXISTS referencia varchar(40),
    ADD COLUMN IF NOT EXISTS proveedor varchar(20),
    ADD COLUMN IF NOT EXISTS codigo_autorizacion varchar(20),
    ADD COLUMN IF NOT EXISTS franquicia varchar(20),
    ADD COLUMN IF NOT EXISTS ultimos_digitos varchar(4),
    ADD COLUMN IF NOT EXISTS detalle_estado varchar(150),
    ADD COLUMN IF NOT EXISTS fecha_actualizacion timestamp;

CREATE UNIQUE INDEX IF NOT EXISTS pagos_referencia_key ON public.pagos (referencia);
CREATE INDEX IF NOT EXISTS pagos_id_reserva_idx ON public.pagos (id_reserva);
CREATE INDEX IF NOT EXISTS pagos_estado_pago_idx ON public.pagos (estado_pago);

COMMIT;
