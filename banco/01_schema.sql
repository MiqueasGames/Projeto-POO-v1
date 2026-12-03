-- =====================================================================
--  Agenda de Bandas Autorais - Rio do Sul e região
--  Script de criação do banco (MySQL 5.7+ / 8.x / MariaDB 10.3+)
--  Execute antes do primeiro uso:   mysql -u root -p < banco/01_schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS agenda_bandas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE agenda_bandas;

-- ---------------------------------------------------------------------
-- Estabelecimento: usuário do sistema (faz login e agenda os eventos)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS estabelecimento (
    codigo      INT          NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(100) NOT NULL,
    cidade      VARCHAR(60)  NOT NULL,
    endereco    VARCHAR(150) NOT NULL,
    login       VARCHAR(40)  NOT NULL,
    senha_hash  VARCHAR(160) NOT NULL,          -- PBKDF2 com salt; nunca a senha pura
    telefone    VARCHAR(11)  NULL,
    PRIMARY KEY (codigo),
    UNIQUE KEY uk_estabelecimento_login (login)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Instrumento: catálogo compartilhado (Guitarra, Baixo, Bateria...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS instrumento (
    codigo  INT         NOT NULL AUTO_INCREMENT,
    nome    VARCHAR(60) NOT NULL,
    tipo    VARCHAR(20) NOT NULL,               -- nome do enum TipoInstrumento
    PRIMARY KEY (codigo),
    UNIQUE KEY uk_instrumento_nome (nome),
    CONSTRAINT ck_instrumento_tipo CHECK
        (tipo IN ('CORDA','PERCUSSAO','SOPRO','TECLADO','VOCAL','ELETRONICO','OUTRO'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Músico
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS musico (
    codigo  INT          NOT NULL AUTO_INCREMENT,
    nome    VARCHAR(100) NOT NULL,
    PRIMARY KEY (codigo)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Banda
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS banda (
    codigo           INT         NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(80) NOT NULL,
    genero_musical   VARCHAR(50) NOT NULL,
    tempo_atividade  INT         NOT NULL DEFAULT 0,   -- em anos
    telefone         VARCHAR(11)  NULL,                -- só números, com DDD
    login            VARCHAR(40)  NULL,                -- acesso da própria banda
    senha_hash       VARCHAR(160) NULL,
    PRIMARY KEY (codigo),
    UNIQUE KEY uk_banda_nome (nome),
    UNIQUE KEY uk_banda_login (login),
    CONSTRAINT ck_banda_tempo CHECK (tempo_atividade >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Banda <>-- Músico  (N:N)  "0..* bandas  x  1..* músicos"
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS banda_musico (
    banda_codigo   INT NOT NULL,
    musico_codigo  INT NOT NULL,
    PRIMARY KEY (banda_codigo, musico_codigo),
    CONSTRAINT fk_bm_banda  FOREIGN KEY (banda_codigo)  REFERENCES banda  (codigo) ON DELETE CASCADE,
    CONSTRAINT fk_bm_musico FOREIGN KEY (musico_codigo) REFERENCES musico (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Músico -- Instrumento  (N:N)  "0..* músicos  x  1..* instrumentos"
-- O instrumento não pode ser excluído enquanto algum músico o tocar (RESTRICT).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS musico_instrumento (
    musico_codigo       INT NOT NULL,
    instrumento_codigo  INT NOT NULL,
    PRIMARY KEY (musico_codigo, instrumento_codigo),
    CONSTRAINT fk_mi_musico      FOREIGN KEY (musico_codigo)      REFERENCES musico      (codigo) ON DELETE CASCADE,
    CONSTRAINT fk_mi_instrumento FOREIGN KEY (instrumento_codigo) REFERENCES instrumento (codigo) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Evento: uma banda toca em um estabelecimento, em data e hora definidas.
-- A data da banda só é "bloqueada" por eventos AGENDADOS; cancelar libera a data.
-- RESTRICT: banda/estabelecimento com histórico de eventos não podem ser excluídos.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS evento (
    codigo                 INT          NOT NULL AUTO_INCREMENT,
    data_evento            DATE         NOT NULL,
    horario                TIME         NOT NULL,
    detalhes               VARCHAR(500) NULL,
    status                 VARCHAR(15)  NOT NULL DEFAULT 'AGENDADO',   -- enum StatusEvento
    banda_codigo           INT          NOT NULL,
    estabelecimento_codigo INT          NULL,        -- NULL = show cadastrado pela própria banda
    local                  VARCHAR(150) NULL,        -- só nos shows da própria banda
    PRIMARY KEY (codigo),
    KEY idx_evento_banda_data (banda_codigo, data_evento),
    KEY idx_evento_data (data_evento),
    CONSTRAINT fk_evento_banda FOREIGN KEY (banda_codigo)
        REFERENCES banda (codigo) ON DELETE RESTRICT,
    CONSTRAINT fk_evento_estabelecimento FOREIGN KEY (estabelecimento_codigo)
        REFERENCES estabelecimento (codigo) ON DELETE RESTRICT,
    CONSTRAINT ck_evento_status CHECK (status IN ('AGENDADO','CANCELADO'))
) ENGINE = InnoDB;
