-- Esquema do banco de dados "escola".
-- Observação: a aplicação já executa estes comandos automaticamente ao iniciar
-- (CREATE ... IF NOT EXISTS). Este arquivo serve para criação manual / documentação.
--
-- Criar o banco:  CREATE DATABASE escola;

-- Sequência usada na geração do número de matrícula (ano + 6 dígitos, ex.: 2026000001)
CREATE SEQUENCE IF NOT EXISTS seq_matricula START 1 MAXVALUE 999999;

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
