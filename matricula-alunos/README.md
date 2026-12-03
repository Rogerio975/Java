# Matrícula de Alunos (Java + Maven + PostgreSQL/JDBC)

Aplicação de console para matrícula de alunos.

## Funcionalidades

- Cadastro com nome, CPF, data de nascimento, e-mail e endereço (entrada pelo teclado)
- **Validação matemática do CPF** (dígitos verificadores, módulo 11; rejeita sequências repetidas)
- **Idade** exibida a partir da data de nascimento (calculada, não armazenada)
- **Número de matrícula automático**: ano + sequência de 6 dígitos do PostgreSQL (ex.: `2026000001`)
- Persistência em PostgreSQL com JDBC (`PreparedStatement`)
- Buscar por matrícula, buscar por CPF, listar, **editar** e **excluir** (por matrícula ou CPF)

## Estrutura

```
src/main/java/br/com/escola/matricula/
├── App.java                          # menu e fluxo de console
├── db/Conexao.java                   # conexão JDBC (variáveis de ambiente)
├── model/Aluno.java
├── repository/AlunoRepository.java   # CRUD: inserir, buscar, listar, atualizar, excluir
├── repository/CpfDuplicadoException.java
└── util/
    ├── CpfValidator.java             # validação e formatação de CPF
    └── Entrada.java                  # leitura e validação de dados do teclado
```

## Pré-requisitos

- JDK 17+
- Maven 3.8+
- PostgreSQL 12+

## Banco de dados

Exemplo com Docker:

```bash
docker run --name pg-escola -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=escola \
  -p 5432:5432 -d postgres:16
```

Ou, em um PostgreSQL já instalado: `CREATE DATABASE escola;`

A tabela e a sequência são criadas automaticamente na primeira execução (veja também `schema.sql`).

### Configuração

Variáveis de ambiente (valores padrão entre parênteses):

| Variável      | Padrão                                  |
|---------------|-----------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/escola` |
| `DB_USER`     | `postgres`                              |
| `DB_PASSWORD` | `postgres`                              |

## Executar

```bash
# direto pelo Maven
mvn compile exec:java

# ou gerando o JAR executável
mvn package
java -jar target/matricula-alunos-1.0.0-shaded.jar
```

Testes (validação de CPF): `mvn test`

## Observações

- Datas no formato `dd/mm/aaaa`.
- Em **editar** e **excluir** informe a matrícula (10 dígitos) ou o CPF (11 dígitos, com ou sem máscara).
- Ao editar, pressione ENTER para manter o valor atual de cada campo. A matrícula nunca muda.
- A sequência de matrícula é limitada a 999.999 alunos (a aplicação falha explicitamente ao esgotar).
