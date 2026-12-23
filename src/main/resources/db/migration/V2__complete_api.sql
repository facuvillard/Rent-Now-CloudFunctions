CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE users ALTER COLUMN password_hash DROP NOT NULL;

ALTER TABLE complexes ADD COLUMN IF NOT EXISTS instagram VARCHAR(255);
ALTER TABLE complexes ADD COLUMN IF NOT EXISTS facebook VARCHAR(255);
ALTER TABLE complexes ADD COLUMN IF NOT EXISTS twitter VARCHAR(255);
ALTER TABLE complexes ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

ALTER TABLE spaces ADD COLUMN IF NOT EXISTS capacity INT;
ALTER TABLE spaces ADD COLUMN IF NOT EXISTS floor_type VARCHAR(100);
ALTER TABLE spaces ADD COLUMN IF NOT EXISTS infrastructure VARCHAR(255);

-- schedules: {"Lunes":{"abre","desde","hasta"}} -> {"MONDAY":{"open","from","to"}}
UPDATE complexes SET schedules = (
    SELECT jsonb_object_agg(
        CASE d.key WHEN 'Lunes' THEN 'MONDAY' WHEN 'Martes' THEN 'TUESDAY' WHEN 'Miercoles' THEN 'WEDNESDAY'
            WHEN 'Jueves' THEN 'THURSDAY' WHEN 'Viernes' THEN 'FRIDAY' WHEN 'Sabado' THEN 'SATURDAY'
            WHEN 'Domingo' THEN 'SUNDAY' ELSE d.key END,
        jsonb_build_object('open', COALESCE(d.value->'abre', d.value->'open', 'false'::jsonb),
            'from', COALESCE(d.value->'desde', d.value->'from'), 'to', COALESCE(d.value->'hasta', d.value->'to'))
    )::text FROM jsonb_each(complexes.schedules::jsonb) d)
WHERE schedules IS NOT NULL AND btrim(schedules) LIKE '{%' AND btrim(schedules) <> '{}';

UPDATE complexes SET booking_parameters = jsonb_build_object(
        'depositPercent', booking_parameters::jsonb->'seña',
        'minHoursBeforeBooking', booking_parameters::jsonb->'tiempoAntesTurno',
        'cancellationHours', booking_parameters::jsonb->'tiempoCancelacion')::text
WHERE booking_parameters IS NOT NULL AND btrim(booking_parameters) LIKE '{%';

CREATE TABLE complex_clients (
    id UUID PRIMARY KEY,
    complex_id UUID NOT NULL REFERENCES complexes(id) ON DELETE CASCADE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    phone VARCHAR(50) NOT NULL,
    email VARCHAR(255),
    UNIQUE (complex_id, phone)
);

ALTER TABLE bookings ADD COLUMN duration_minutes INT;
UPDATE bookings SET duration_minutes = duration_hours * 60;
ALTER TABLE bookings ALTER COLUMN duration_minutes SET NOT NULL;
ALTER TABLE bookings DROP COLUMN duration_hours;
ALTER TABLE bookings ADD COLUMN series_id UUID;
UPDATE bookings SET current_status = 'EN_CURSO' WHERE current_status = 'EN_HORARIO';
UPDATE booking_status_history SET status = 'EN_CURSO' WHERE status = 'EN_HORARIO';

DO $$
DECLARE conflicting TEXT;
BEGIN
    SELECT string_agg(a.id || ' / ' || b.id, ', ') INTO conflicting
    FROM bookings a JOIN bookings b ON a.space_id = b.space_id AND a.id < b.id
        AND a.start_time < b.end_time AND b.start_time < a.end_time
    WHERE a.current_status <> 'CANCELADA' AND b.current_status <> 'CANCELADA';
    IF conflicting IS NOT NULL THEN
        RAISE EXCEPTION 'Hay reservas superpuestas; cancelá una de cada par antes de migrar: %', conflicting;
    END IF;
END $$;

ALTER TABLE bookings ADD CONSTRAINT bookings_no_overlap
    EXCLUDE USING gist (space_id WITH =, tsrange(start_time, end_time) WITH &&)
    WHERE (current_status <> 'CANCELADA');

-- las valoraciones repetidas de una reserva se conservan, pero desvinculadas
UPDATE reviews r SET booking_id = NULL
WHERE booking_id IS NOT NULL AND EXISTS (SELECT 1 FROM reviews o WHERE o.booking_id = r.booking_id AND o.id < r.id);
CREATE UNIQUE INDEX reviews_one_per_booking ON reviews (booking_id) WHERE booking_id IS NOT NULL;

CREATE TABLE password_reset_tokens (
    token_hash VARCHAR(64) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP
);

CREATE TABLE media_files (
    name VARCHAR(100) PRIMARY KEY,
    owner_id UUID REFERENCES users(id) ON DELETE SET NULL,
    content_type VARCHAR(50) NOT NULL
);
