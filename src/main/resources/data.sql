-- Insert Initial Users (password is 'password123')
INSERT INTO users (id, email, password_hash, first_name, last_name, role, phone, province, city, address, is_enabled)
VALUES 
('a0000000-0000-0000-0000-000000000001', 'admin@rentnow.com', '$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u', 'Admin', 'RentNow', 'ADMIN', '3512345678', 'Córdoba', 'Córdoba', 'Av. Colón 1200', true),
('a0000000-0000-0000-0000-000000000002', 'owner@rentnow.com', '$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u', 'Gonzalo', 'Pérez', 'OWNER', '3519876543', 'Córdoba', 'Córdoba', 'Av. Rafael Núñez 4500', true),
('a0000000-0000-0000-0000-000000000003', 'client@rentnow.com', '$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u', 'Lucas', 'Martínez', 'CLIENT', '3515554433', 'Córdoba', 'Córdoba', 'Bv. San Juan 500', true)
ON CONFLICT (email) DO NOTHING;

-- Insert Complexes
INSERT INTO complexes (id, name, phone, email, province, city, neighborhood, street, number, latitude, longitude, photos, schedules, booking_parameters, average_rating, is_enabled)
VALUES
(
    'c0000000-0000-0000-0000-000000000001',
    'Complejo Deportivo Don Balón',
    '3514441122',
    'donbalon@rentnow.com',
    'Córdoba',
    'Córdoba',
    'Cerro de las Rosas',
    'Av. Rafael Núñez',
    '4200',
    -31.3785,
    -64.2384,
    '["https://images.unsplash.com/photo-1529900245534-47fbf76681e0?w=800", "https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800"]',
    '{"Lunes": {"abre": true, "desde": "08:00", "hasta": "23:00"}, "Martes": {"abre": true, "desde": "08:00", "hasta": "23:00"}, "Miercoles": {"abre": true, "desde": "08:00", "hasta": "23:00"}, "Jueves": {"abre": true, "desde": "08:00", "hasta": "23:00"}, "Viernes": {"abre": true, "desde": "08:00", "hasta": "23:00"}, "Sabado": {"abre": true, "desde": "09:00", "hasta": "22:00"}, "Domingo": {"abre": true, "desde": "09:00", "hasta": "20:00"}}',
    '{"seña": 50, "tiempoAntesTurno": 3, "tiempoCancelacion": 24}',
    4.8,
    true
),
(
    'c0000000-0000-0000-0000-000000000002',
    'Arena Pádel & Fútbol Club',
    '3518889900',
    'arenapadel@rentnow.com',
    'Córdoba',
    'Córdoba',
    'Nueva Córdoba',
    'Bv. Chacabuco',
    '1150',
    -31.4285,
    -64.1865,
    '["https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800", "https://images.unsplash.com/photo-1568605117036-5fe5e7bab0b7?w=800"]',
    '{"Lunes": {"abre": true, "desde": "07:00", "hasta": "00:00"}, "Martes": {"abre": true, "desde": "07:00", "hasta": "00:00"}, "Miercoles": {"abre": true, "desde": "07:00", "hasta": "00:00"}, "Jueves": {"abre": true, "desde": "07:00", "hasta": "00:00"}, "Viernes": {"abre": true, "desde": "07:00", "hasta": "01:00"}, "Sabado": {"abre": true, "desde": "08:00", "hasta": "01:00"}, "Domingo": {"abre": true, "desde": "08:00", "hasta": "22:00"}}',
    '{"seña": 40, "tiempoAntesTurno": 2, "tiempoCancelacion": 12}',
    4.9,
    true
)
ON CONFLICT (id) DO NOTHING;

-- Link Owners to Complexes
INSERT INTO complex_owners (complex_id, user_id)
VALUES 
('c0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000002'),
('c0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000002')
ON CONFLICT DO NOTHING;

-- Insert Spaces / Pitches (using valid hexadecimal UUIDs: b000...)
INSERT INTO spaces (id, complex_id, name, description, space_type, price, status, photos, is_enabled)
VALUES
(
    'b0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'Cancha 1 - Fútbol 5 Techada',
    'Césped sintético premium importado con iluminación LED profesional y vestuarios con duchas de agua caliente.',
    'Fútbol 5',
    18000,
    'Disponible',
    '["https://images.unsplash.com/photo-1529900245534-47fbf76681e0?w=800"]',
    true
),
(
    'b0000000-0000-0000-0000-000000000002',
    'c0000000-0000-0000-0000-000000000001',
    'Cancha 2 - Fútbol 7 Aire Libre',
    'Césped natural nivelado ideal para partidos de 7 vs 7 con bancos de suplentes.',
    'Fútbol 7',
    25000,
    'Disponible',
    '["https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800"]',
    true
),
(
    'b0000000-0000-0000-0000-000000000003',
    'c0000000-0000-0000-0000-000000000002',
    'Pádel Court Central',
    'Cancha de pádel panorámica de cristal templado y césped azul monofilamento.',
    'Pádel',
    15000,
    'Disponible',
    '["https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800"]',
    true
)
ON CONFLICT (id) DO NOTHING;

-- Insert Sample Reviews (using valid hexadecimal UUIDs: e000...)
INSERT INTO reviews (id, complex_id, client_id, client_name, score, comment, created_at)
VALUES
(
    'e0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000003',
    'Lucas Martínez',
    5,
    'Excelentes canchas de fútbol 5, el sintético impecable y los vestuarios muy limpios.',
    NOW() - INTERVAL '3 days'
),
(
    'e0000000-0000-0000-0000-000000000002',
    'c0000000-0000-0000-0000-000000000002',
    'a0000000-0000-0000-0000-000000000003',
    'Lucas Martínez',
    5,
    'La mejor cancha de pádel de Nueva Córdoba. Iluminación perfecta.',
    NOW() - INTERVAL '1 day'
)
ON CONFLICT (id) DO NOTHING;
