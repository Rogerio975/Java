-- Execute este script com psql já conectado ao banco "escola".
-- Por exemplo: psql -d escola -f schema.sql

-- Sequência usada na geração do número de matrícula (ano + 6 dígitos, ex.: 2026000001)
CREATE SEQUENCE seq_matricula
    START WITH 1
    INCREMENT BY 1
    MINVALUE 1
    MAXVALUE 999999
    NO CYCLE;

CREATE TABLE alunos (
    id              BIGSERIAL    PRIMARY KEY,
    matricula       VARCHAR(10)  NOT NULL,
    nome            VARCHAR(150) NOT NULL,
    cpf             VARCHAR(11)  NOT NULL,          -- somente dígitos
    data_nascimento DATE         NOT NULL,          -- a idade é calculada, não armazenada
    email           VARCHAR(150) NOT NULL,
    endereco        VARCHAR(255) NOT NULL,
    cep             VARCHAR(8),
    criado_em       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_alunos_matricula UNIQUE (matricula),
    CONSTRAINT uq_alunos_cpf       UNIQUE (cpf),
    CONSTRAINT ck_alunos_cpf       CHECK (regexp_match(cpf, '^[0-9]{11}$') IS NOT NULL),
    CONSTRAINT ck_alunos_cep       CHECK (cep IS NULL OR regexp_match(cep, '^[0-9]{8}$') IS NOT NULL)
);
