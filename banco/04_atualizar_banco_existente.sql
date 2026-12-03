-- Para quem JÁ TEM o banco da versão anterior e não quer apagar os dados.
-- Execute UMA vez, o script inteiro. (Banco novo: use o 00_workbench_tudo_em_um.sql.)
USE agenda_bandas;

ALTER TABLE estabelecimento ADD COLUMN telefone VARCHAR(11) NULL;

ALTER TABLE banda
    ADD COLUMN telefone   VARCHAR(11)  NULL,
    ADD COLUMN login      VARCHAR(40)  NULL,
    ADD COLUMN senha_hash VARCHAR(160) NULL,
    ADD UNIQUE KEY uk_banda_login (login);

ALTER TABLE evento
    MODIFY COLUMN estabelecimento_codigo INT NULL,
    ADD COLUMN local VARCHAR(150) NULL;

-- Bandas que já existiam ficam sem acesso. Para liberar uma, tire o "-- " da linha
-- abaixo, ajuste o login e o nome, execute e peça para a banda TROCAR a senha (123456).
-- UPDATE banda SET login = 'minhabanda', senha_hash = '65536:ZayrhfI9EI/39X4qlKZA2A==:+2fLbxs/K+oXCS0G6swC3A8KOJrKjd+kSLQMkgfrAaQ=' WHERE nome = 'Nome da Banda';
