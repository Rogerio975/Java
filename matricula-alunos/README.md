# Matrícula de Alunos (JavaFX + Maven + PostgreSQL/JDBC)

Aplicação desktop JavaFX para matrícula de alunos.

## Funcionalidades

- Cadastro com nome, CPF, data de nascimento, e-mail, endereço e CEP
- **Validação matemática do CPF** (dígitos verificadores, módulo 11; rejeita sequências repetidas)
- **Idade** exibida a partir da data de nascimento (calculada, não armazenada)
- Data de nascimento validada: não aceita datas futuras nem idade superior a 120 anos
- **Número de matrícula automático**: ano + sequência de 6 dígitos do PostgreSQL (ex.: `2026000001`)
- Persistência em PostgreSQL com JDBC (`PreparedStatement`)
- Buscar por matrícula, buscar por CPF, listar, **editar** e **excluir** (por matrícula ou CPF)

## Estrutura

```text
src/main/java/br/com/escola/matricula/
├── App.java                          # ponto de entrada compatível com execução direta no IDE
├── MatriculaApplication.java         # interface JavaFX e fluxo da aplicação
├── db/Conexao.java                   # conexão JDBC (variáveis de ambiente)
├── model/Aluno.java
├── repository/AlunoRepository.java   # CRUD: inserir, buscar, listar, atualizar, excluir
├── repository/CpfDuplicadoException.java
└── util/
    ├── CepValidator.java              # validação e formatação de CEP
    └── CpfValidator.java              # validação e formatação de CPF
```

## Pré-requisitos

- JDK 17+
- Maven 3.8+
- PostgreSQL 12+
- Ambiente gráfico compatível com JavaFX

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

| Variável      | Padrão                                   |
|---------------|------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/escola` |
| `DB_USER`     | `postgres`                               |
| `DB_PASSWORD` | `postgres`                               |

## Executar

```bash
# compilar e executar a aplicação JavaFX
mvn clean javafx:run
```

Testes: `mvn test`

## Observações

- Selecione um aluno na tabela para editar ou excluir seus dados.
- Informe o CEP com 8 dígitos (com ou sem hífen); o campo é obrigatório.
- Use a busca por matrícula ou CPF para localizar alunos.
- A matrícula é gerada automaticamente no cadastro; não pode ser alterada.
- Datas de nascimento podem ser escolhidas no calendário ou digitadas como `ddmmaaaa`; as barras são inseridas automaticamente.
- A tela se reorganiza em uma coluna em janelas estreitas, com rolagem para acessar todo o conteúdo.
- Em **editar** e **excluir** informe a matrícula (10 dígitos) ou o CPF (11 dígitos, com ou sem máscara).
- Ao editar, pressione ENTER para manter o valor atual de cada campo. A matrícula nunca muda.
- A sequência de matrícula é limitada a 999.999 alunos (a aplicação falha explicitamente ao esgotar).
