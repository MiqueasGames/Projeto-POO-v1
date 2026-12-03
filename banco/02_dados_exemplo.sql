-- =====================================================================
--  Dados de EXEMPLO (todos fictícios) para testar o sistema.
--  Execute uma única vez, depois do 01_schema.sql:
--      mysql -u root -p < banco/02_dados_exemplo.sql
--  Logins de teste (senha de todos: 123456):
--      bardovale | vilarock | pubrioverde | cafetaio
--  As datas dos eventos são relativas a CURDATE(): o exemplo sempre
--  mostra shows realizados, próximos e cancelados.
-- =====================================================================

USE agenda_bandas;

-- ---------------- Estabelecimentos ----------------
INSERT INTO estabelecimento (codigo, nome, cidade, endereco, login, senha_hash) VALUES
(1, 'Bar do Vale',                'Rio do Sul', 'Rua das Palmeiras, 120 - Centro', 'bardovale',   '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ='),
(2, 'Casa de Shows Vila Rock',    'Ibirama',    'Avenida Principal, 800',          'vilarock',    '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ='),
(3, 'Pub Rio Verde',              'Lontras',    'Rua do Comércio, 55',             'pubrioverde', '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ='),
(4, 'Café Cultural Taió',         'Taió',       'Praça Central, 10',               'cafetaio',    '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=');

-- ---------------- Instrumentos ----------------
INSERT INTO instrumento (codigo, nome, tipo) VALUES
(1,  'Guitarra',      'CORDA'),
(2,  'Violão',        'CORDA'),
(3,  'Baixo',         'CORDA'),
(4,  'Bateria',       'PERCUSSAO'),
(5,  'Percussão',     'PERCUSSAO'),
(6,  'Teclado',       'TECLADO'),
(7,  'Vocal',         'VOCAL'),
(8,  'Saxofone',      'SOPRO'),
(9,  'Gaita',         'SOPRO'),
(10, 'Violino',       'CORDA'),
(11, 'Sanfona',       'OUTRO'),
(12, 'Sintetizador',  'ELETRONICO');

-- ---------------- Músicos ----------------
INSERT INTO musico (codigo, nome) VALUES
(1,  'Carla Mendes'),
(2,  'Rafael Becker'),
(3,  'Thiago Schmitt'),
(4,  'Lucas Zimmermann'),
(5,  'Marina Pereira'),
(6,  'Diego Hoffmann'),
(7,  'Juliana Kuhnen'),
(8,  'Pedro Vieira'),
(9,  'Fernanda Rosa'),
(10, 'Gustavo Lenz'),
(11, 'Aline Cardoso'),
(12, 'Bruno Fischer'),
(13, 'Camila Dalmolin'),
(14, 'Henrique Schroeder'),
(15, 'Otávio Brandt'),
(16, 'Larissa Wolf');

-- ---------------- Músico x Instrumento ----------------
INSERT INTO musico_instrumento (musico_codigo, instrumento_codigo) VALUES
(1, 7), (1, 2),
(2, 1),
(3, 3),
(4, 4),
(5, 6), (5, 7),
(6, 1), (6, 2),
(7, 10),
(8, 3), (8, 5),
(9, 7),
(10, 4), (10, 5),
(11, 11), (11, 7),
(12, 8), (12, 9),
(13, 1), (13, 12),
(14, 3),
(15, 1), (15, 7),
(16, 4);

-- ---------------- Bandas ----------------
INSERT INTO banda (codigo, nome, genero_musical, tempo_atividade) VALUES
(1, 'Névoa do Vale', 'Rock alternativo', 6),
(2, 'Rio Acima',     'Folk',             4),
(3, 'Pólvora Lenta', 'Punk rock',        8),
(4, 'Maré Baixa',    'Reggae',           3),
(5, 'Ponte Velha',   'Indie',            2),
(6, 'Cinza Azul',    'Rock alternativo', 2);

-- Acesso das bandas de exemplo (senha de todas: 123456)
UPDATE banda SET login = 'nevoadovale', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000001' WHERE codigo = 1;
UPDATE banda SET login = 'rioacima', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000002' WHERE codigo = 2;
UPDATE banda SET login = 'polvoralenta', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000003' WHERE codigo = 3;
UPDATE banda SET login = 'marebaixa', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000004' WHERE codigo = 4;
UPDATE banda SET login = 'pontevelha', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000005' WHERE codigo = 5;
UPDATE banda SET login = 'cinzaazul', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=', telefone = '47999000006' WHERE codigo = 6;

-- ---------------- Banda x Músico ----------------
-- Carla (1), Rafael (2), Pedro (8), Gustavo (10) e Marina (5) tocam em mais de uma banda.
INSERT INTO banda_musico (banda_codigo, musico_codigo) VALUES
(1, 1), (1, 2), (1, 3), (1, 4),
(2, 1), (2, 7), (2, 8), (2, 11),
(3, 6), (3, 14), (3, 10), (3, 9),
(4, 8), (4, 12), (4, 5), (4, 10),
(5, 13), (5, 2), (5, 5),
(6, 15), (6, 16);

-- ---------------- Eventos ----------------
INSERT INTO evento (data_evento, horario, detalhes, status, banda_codigo, estabelecimento_codigo) VALUES
-- já realizados
(CURDATE() - INTERVAL 45 DAY, '21:00', 'Lançamento do EP',                       'AGENDADO',  1, 1),
(CURDATE() - INTERVAL 38 DAY, '19:30', 'Sessão acústica',                        'AGENDADO',  2, 4),
(CURDATE() - INTERVAL 30 DAY, '22:00', 'Noite punk, entrada franca',             'AGENDADO',  3, 2),
(CURDATE() - INTERVAL 21 DAY, '20:00', 'Couvert R$ 15',                          'AGENDADO',  4, 1),
(CURDATE() - INTERVAL 14 DAY, '21:30', NULL,                                     'AGENDADO',  1, 3),
(CURDATE() -  INTERVAL 9 DAY, '20:30', 'Show de abertura do festival do café',   'AGENDADO',  5, 4),
(CURDATE() -  INTERVAL 3 DAY, '22:30', 'Couvert R$ 20',                          'AGENDADO',  3, 1),
-- próximos
(CURDATE() +  INTERVAL 4 DAY, '21:00', 'Couvert R$ 20. Lotação 120 pessoas',     'AGENDADO',  1, 1),
(CURDATE() +  INTERVAL 6 DAY, '19:00', 'Música ao vivo com jantar',              'AGENDADO',  2, 4),
(CURDATE() +  INTERVAL 9 DAY, '22:00', 'Entrada R$ 25',                          'AGENDADO',  3, 2),
(CURDATE() + INTERVAL 11 DAY, '21:00', 'Noite do reggae',                        'AGENDADO',  4, 3),
(CURDATE() + INTERVAL 13 DAY, '20:30', NULL,                                     'AGENDADO',  5, 1),
(CURDATE() + INTERVAL 18 DAY, '22:00', 'Couvert R$ 30',                          'AGENDADO',  1, 2),
(CURDATE() + INTERVAL 20 DAY, '21:00', 'Primeira apresentação da banda no pub',  'AGENDADO',  6, 3),
(CURDATE() + INTERVAL 25 DAY, '19:30', 'Show de encerramento do ano',            'AGENDADO',  2, 1),
(CURDATE() + INTERVAL 33 DAY, '22:00', 'Couvert R$ 20',                          'AGENDADO',  3, 3),
(CURDATE() + INTERVAL 41 DAY, '21:00', NULL,                                     'AGENDADO',  4, 2),
(CURDATE() + INTERVAL 52 DAY, '20:00', 'Noite de MPB e rock regional',           'AGENDADO',  1, 4),
(CURDATE() + INTERVAL 70 DAY, '21:30', 'Entrada franca',                         'AGENDADO',  5, 2),
-- cancelados (a data fica livre para a banda)
(CURDATE() + INTERVAL 16 DAY, '22:00', 'Cancelado: problema no sistema de som',  'CANCELADO', 3, 1),
(CURDATE() +  INTERVAL 8 DAY, '21:00', 'Cancelado: banda com integrante doente', 'CANCELADO', 6, 4);
