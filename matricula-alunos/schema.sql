-- Execute com psql conectado a um banco existente (por exemplo, postgres).
-- PostgreSQL não oferece CREATE DATABASE IF NOT EXISTS; \gexec executa
-- CREATE DATABASE somente quando escola ainda não existe.
SELECT 'CREATE DATABASE escola'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'escola')
\gexec

\connect escola

-- Sequência usada na geração do número de matrícula (ano + 6 dígitos, ex.: 2026000001)
CREATE SEQUENCE IF NOT EXISTS seq_matricula START WITH 1 MAXVALUE 999999;

CREATE TABLE IF NOT EXISTS alunos (
    id              BIGSERIAL    PRIMARY KEY,
    matricula       VARCHAR(10)  NOT NULL,
    nome            VARCHAR(150) NOT NULL,
    cpf             VARCHAR(11)  NOT NULL,          -- somente dígitos
    data_nascimento DATE         NOT NULL,          -- a idade é calculada, não armazenada
    email           VARCHAR(150) NOT NULL,
    endereco        VARCHAR(255) NOT NULL,
    criado_em       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_alunos_matricula UNIQUE (matricula),
    CONSTRAINT uq_alunos_cpf       UNIQUE (cpf),
    CONSTRAINT ck_alunos_cpf       CHECK (cpf ~ '^[0-9]{11}$')
);
