-- Solo perfil dev. Contraseña de las tres cuentas: password123
INSERT INTO users (id, email, password_hash, first_name, last_name, role, phone, province, city, is_enabled) VALUES
('a0000000-0000-0000-0000-000000000001','admin@rentnow.com','$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u','Admin','RentNow','ADMIN','3512345678','Córdoba','Córdoba',true),
('a0000000-0000-0000-0000-000000000002','owner@rentnow.com','$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u','Gonzalo','Pérez','OWNER','3519876543','Córdoba','Córdoba',true),
('a0000000-0000-0000-0000-000000000003','client@rentnow.com','$2a$10$IT/r5vG2PiYlg3MD/r6OfeaLm9OWlsaF1KSfsrHEfgudNlmMoEF5u','Lucas','Martínez','CLIENT','3515554433','Córdoba','Córdoba',true)
ON CONFLICT DO NOTHING;

INSERT INTO complexes (id, name, phone, email, province, city, neighborhood, street, number, latitude, longitude, photos, schedules, booking_parameters, average_rating, is_enabled) VALUES
('c0000000-0000-0000-0000-000000000001','Complejo Deportivo Don Balón','3514441122','donbalon@rentnow.com','Córdoba','Córdoba','Cerro de las Rosas','Av. Rafael Núñez','4200',-31.3785,-64.2384,'[]',
'{"MONDAY":{"open":true,"from":"08:00","to":"23:00"},"TUESDAY":{"open":true,"from":"08:00","to":"23:00"},"WEDNESDAY":{"open":true,"from":"08:00","to":"23:00"},"THURSDAY":{"open":true,"from":"08:00","to":"23:00"},"FRIDAY":{"open":true,"from":"08:00","to":"01:00"},"SATURDAY":{"open":true,"from":"09:00","to":"01:00"},"SUNDAY":{"open":true,"from":"09:00","to":"20:00"}}',
'{"depositPercent":50,"minHoursBeforeBooking":3,"cancellationHours":24}',0,true)
ON CONFLICT DO NOTHING;

INSERT INTO complex_owners (complex_id, user_id) VALUES ('c0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000002') ON CONFLICT DO NOTHING;

INSERT INTO spaces (id, complex_id, name, description, space_type, price, status, photos, capacity, floor_type, infrastructure, is_enabled) VALUES
('b0000000-0000-0000-0000-000000000001','c0000000-0000-0000-0000-000000000001','Cancha 1','Fútbol 5 techada','Fútbol 5',18000,'Disponible','[]',10,'Césped sintético','Techada',true),
('b0000000-0000-0000-0000-000000000002','c0000000-0000-0000-0000-000000000001','Cancha 2','Fútbol 7 al aire libre','Fútbol 7',25000,'Disponible','[]',14,'Césped natural','Aire libre',true)
ON CONFLICT DO NOTHING;
