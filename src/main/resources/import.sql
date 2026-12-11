-- 3 tipos
INSERT INTO tipos (nombre) VALUES ('Fuego');
INSERT INTO tipos (nombre) VALUES ('Agua');
INSERT INTO tipos (nombre) VALUES ('Planta');

-- 18 cartas
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F01', 'Dragón Ígneo', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 9, 8, '/img/criaturas/dragon-igneo.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F02', 'Fénix Carmesí', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 9, 5, '/img/criaturas/fenix-carmesi.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F03', 'Salamandra Ámbar', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 8, 3, '/img/criaturas/salamandra-ambar.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F04', 'Gólem de Magma', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 5, 8, '/img/criaturas/golem-de-magma.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F05', 'Zorro Solar', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 6, 5, '/img/criaturas/zorro-solar.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('F06', 'Chispa Errante', (SELECT id FROM tipos WHERE nombre = 'Fuego'), 4, 4, '/img/criaturas/chispa-errante.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A01', 'Leviatán Azul', (SELECT id FROM tipos WHERE nombre = 'Agua'), 9, 7, '/img/criaturas/leviatan-azul.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A02', 'Sirena de Coral', (SELECT id FROM tipos WHERE nombre = 'Agua'), 8, 4, '/img/criaturas/sirena-de-coral.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A03', 'Tortuga Abisal', (SELECT id FROM tipos WHERE nombre = 'Agua'), 3, 10, '/img/criaturas/tortuga-abisal.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A04', 'Centinela de Mareas', (SELECT id FROM tipos WHERE nombre = 'Agua'), 5, 8, '/img/criaturas/centinela-de-mareas.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A05', 'Náiade de Bruma', (SELECT id FROM tipos WHERE nombre = 'Agua'), 6, 5, '/img/criaturas/naiade-de-bruma.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('A06', 'Pez Linterna', (SELECT id FROM tipos WHERE nombre = 'Agua'), 4, 4, '/img/criaturas/pez-linterna.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P01', 'Ent Ancestral', (SELECT id FROM tipos WHERE nombre = 'Planta'), 4, 10, '/img/criaturas/ent-ancestral.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P02', 'Lobo de Musgo', (SELECT id FROM tipos WHERE nombre = 'Planta'), 9, 4, '/img/criaturas/lobo-de-musgo.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P03', 'Espinazo Verde', (SELECT id FROM tipos WHERE nombre = 'Planta'), 8, 4, '/img/criaturas/espinazo-verde.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P04', 'Guardián de Raíces', (SELECT id FROM tipos WHERE nombre = 'Planta'), 5, 9, '/img/criaturas/guardian-de-raices.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P05', 'Dríada del Alba', (SELECT id FROM tipos WHERE nombre = 'Planta'), 6, 5, '/img/criaturas/driada-del-alba.webp');
INSERT INTO cartas (codigo, nombre, tipo_id, ataque, defensa, imagen) VALUES ('P06', 'Brote Saltarín', (SELECT id FROM tipos WHERE nombre = 'Planta'), 3, 5, '/img/criaturas/brote-saltarin.webp');

-- 3 mazos del ordenador
INSERT INTO mazos (codigo, nombre, predefinido) VALUES ('FURIA', 'Furia Elemental', true);
INSERT INTO mazos (codigo, nombre, predefinido) VALUES ('GUARDIANES', 'Guardianes del Nexus', true);
INSERT INTO mazos (codigo, nombre, predefinido) VALUES ('EQUILIBRIO', 'Equilibrio Primordial', true);

-- 24 asociaciones mazo-carta (tabla intermedia N:M)
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'F01'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'F03'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'F05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'A02'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'A05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'P02'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'P03'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'FURIA'), (SELECT id FROM cartas WHERE codigo = 'P05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'F04'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'F05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'A03'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'A04'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'A05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'P01'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'P04'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'GUARDIANES'), (SELECT id FROM cartas WHERE codigo = 'P05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'F02'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'F04'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'F05'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'A02'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'A03'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'P03'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'P04'));
INSERT INTO mazo_carta (mazo_id, carta_id) VALUES ((SELECT id FROM mazos WHERE codigo = 'EQUILIBRIO'), (SELECT id FROM cartas WHERE codigo = 'P05'));