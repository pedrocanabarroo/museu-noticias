-- =====================================================================
-- Museu Treze de Maio - Modulo de Noticias
-- Script 01: criacao do banco e das tabelas
-- Execute ANTES do script 02_carga_inicial.sql
-- =====================================================================

-- Garante acentos corretos independentemente do cliente usado para executar o script
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS museu_noticias;

CREATE DATABASE museu_noticias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE museu_noticias;

-- ---------------------------------------------------------------------
-- Tabela usuario
-- senha_hash guarda o hash BCrypt (nunca a senha em texto puro)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id            INT           NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(100)  NOT NULL,
    email         VARCHAR(150)  NOT NULL,
    senha_hash    VARCHAR(255)  NOT NULL,
    perfil        VARCHAR(20)   NOT NULL,
    ativo         BOOLEAN       NOT NULL DEFAULT TRUE,
    data_cadastro DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMINISTRADOR', 'EDITOR', 'LEITOR'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela categoria
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
    id        INT           NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(80)   NOT NULL,
    descricao VARCHAR(255)  NULL,
    ativa     BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uq_categoria_nome UNIQUE (nome)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabela noticia
-- imagem_capa guarda o CAMINHO relativo do arquivo (ex.: uploads/abc.png)
-- data_publicacao so e preenchida quando a situacao for PUBLICADA
-- ---------------------------------------------------------------------
CREATE TABLE noticia (
    id              INT           NOT NULL AUTO_INCREMENT,
    titulo          VARCHAR(200)  NOT NULL,
    resumo          VARCHAR(500)  NOT NULL,
    texto           TEXT          NOT NULL,
    imagem_capa     VARCHAR(255)  NULL,
    categoria_id    INT           NOT NULL,
    autor_id        INT           NOT NULL,
    situacao        VARCHAR(20)   NOT NULL DEFAULT 'RASCUNHO',
    destaque        BOOLEAN       NOT NULL DEFAULT FALSE,
    data_criacao    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_publicacao DATETIME      NULL,
    CONSTRAINT pk_noticia PRIMARY KEY (id),
    CONSTRAINT fk_noticia_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT fk_noticia_autor     FOREIGN KEY (autor_id)     REFERENCES usuario (id),
    CONSTRAINT ck_noticia_situacao CHECK (situacao IN ('RASCUNHO', 'PUBLICADA', 'ARQUIVADA'))
) ENGINE=InnoDB;

-- Indice da consulta principal do feed (publicadas, da mais recente para a mais antiga)
CREATE INDEX idx_noticia_feed ON noticia (situacao, data_publicacao);


