-- Dos estados: toda reserva no cancelada pasa a confirmada. No se borran datos:
-- las tablas y columnas que ya no se usan quedan en la base.
UPDATE bookings SET current_status = 'CONFIRMADA' WHERE current_status <> 'CANCELADA';
ALTER TABLE bookings ALTER COLUMN current_status SET DEFAULT 'CONFIRMADA';

ALTER TABLE spaces ADD COLUMN turn_minutes INT NOT NULL DEFAULT 60
    CONSTRAINT spaces_turn_minutes CHECK (turn_minutes IN (60, 90, 120));
