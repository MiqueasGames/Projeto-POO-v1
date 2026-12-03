-- =====================================================================
--  Consultas prontas para rodar no MySQL Workbench (dados extraídos do
--  sistema). Para executar UMA consulta: selecione-a e use Ctrl+Enter.
--  Dica: no painel de resultado, "Export" salva em CSV para gerar gráficos
--  no Excel/Planilhas.
-- =====================================================================
USE agenda_bandas;

-- 0) Conferência: quantos registros existem em cada tabela
SELECT 'estabelecimento' AS tabela, COUNT(*) AS registros FROM estabelecimento
UNION ALL SELECT 'instrumento',        COUNT(*) FROM instrumento
UNION ALL SELECT 'musico',             COUNT(*) FROM musico
UNION ALL SELECT 'banda',              COUNT(*) FROM banda
UNION ALL SELECT 'banda_musico',       COUNT(*) FROM banda_musico
UNION ALL SELECT 'musico_instrumento', COUNT(*) FROM musico_instrumento
UNION ALL SELECT 'evento',             COUNT(*) FROM evento;

-- 1) Agenda completa: quem toca, onde e quando
SELECT e.data_evento AS data, e.horario, b.nome AS banda, COALESCE(s.nome, e.local) AS local,
       s.cidade, e.status, e.detalhes
FROM evento e
JOIN banda b            ON b.codigo = e.banda_codigo
LEFT JOIN estabelecimento s ON s.codigo = e.estabelecimento_codigo
ORDER BY e.data_evento, e.horario;

-- 2) Disponibilidade de uma banda em uma data (altere as duas variáveis)
--    Execute as 3 linhas juntas (selecione-as e Ctrl+Enter).
SET @banda = 1;
SET @data  = CURDATE() + INTERVAL 4 DAY;
SELECT IF(COUNT(*) = 0, 'DISPONÍVEL', 'INDISPONÍVEL') AS situacao
FROM evento
WHERE banda_codigo = @banda AND data_evento = @data AND status = 'AGENDADO';

-- 3) Integrantes de cada banda com seus instrumentos
SELECT b.nome AS banda, m.nome AS musico,
       GROUP_CONCAT(i.nome ORDER BY i.nome SEPARATOR ', ') AS instrumentos
FROM banda b
JOIN banda_musico bm        ON bm.banda_codigo = b.codigo
JOIN musico m               ON m.codigo = bm.musico_codigo
JOIN musico_instrumento mi  ON mi.musico_codigo = m.codigo
JOIN instrumento i          ON i.codigo = mi.instrumento_codigo
GROUP BY b.codigo, b.nome, m.codigo, m.nome
ORDER BY b.nome, m.nome;

-- 4) Músicos que participam de mais de uma banda
SELECT m.nome AS musico, COUNT(bm.banda_codigo) AS qtd_bandas,
       GROUP_CONCAT(b.nome ORDER BY b.nome SEPARATOR ', ') AS bandas
FROM musico m
JOIN banda_musico bm ON bm.musico_codigo = m.codigo
JOIN banda b         ON b.codigo = bm.banda_codigo
GROUP BY m.codigo, m.nome
HAVING COUNT(bm.banda_codigo) > 1
ORDER BY qtd_bandas DESC, m.nome;

-- 5) Shows agendados por mês (ano corrente)
SELECT MONTH(data_evento) AS mes, COUNT(*) AS shows
FROM evento
WHERE status = 'AGENDADO' AND YEAR(data_evento) = YEAR(CURDATE())
GROUP BY MONTH(data_evento)
ORDER BY mes;

-- 6) Ranking de bandas por número de shows agendados
SELECT b.nome AS banda, COUNT(e.codigo) AS shows
FROM banda b
LEFT JOIN evento e ON e.banda_codigo = b.codigo AND e.status = 'AGENDADO'
GROUP BY b.codigo, b.nome
ORDER BY shows DESC, b.nome;

-- 7) Shows por cidade
SELECT s.cidade, COUNT(*) AS shows
FROM evento e
JOIN estabelecimento s ON s.codigo = e.estabelecimento_codigo
WHERE e.status = 'AGENDADO'
GROUP BY s.cidade
ORDER BY shows DESC, s.cidade;

-- 8) Shows por dia da semana (1 = domingo ... 7 = sábado)
SELECT DAYOFWEEK(data_evento) AS dia_da_semana, COUNT(*) AS shows
FROM evento
WHERE status = 'AGENDADO'
GROUP BY DAYOFWEEK(data_evento)
ORDER BY dia_da_semana;

-- 9) Agendados x cancelados
SELECT status, COUNT(*) AS eventos FROM evento GROUP BY status;

-- 10) Bandas por gênero musical
SELECT genero_musical, COUNT(*) AS bandas
FROM banda GROUP BY genero_musical ORDER BY bandas DESC, genero_musical;

-- 11) Quantos músicos tocam cada instrumento
SELECT i.nome AS instrumento, COUNT(mi.musico_codigo) AS musicos
FROM instrumento i
LEFT JOIN musico_instrumento mi ON mi.instrumento_codigo = i.codigo
GROUP BY i.codigo, i.nome
ORDER BY musicos DESC, i.nome;
