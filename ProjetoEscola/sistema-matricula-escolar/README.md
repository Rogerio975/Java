# Sistema de matrícula escolar

Aplicação de console para cadastrar, consultar, editar e excluir alunos. A idade é calculada a partir da data de nascimento, e a matrícula é gerada automaticamente pelo banco.

## Requisitos

- Java 17 ou superior
- Maven
- SQLite (padrão) ou MySQL

## Executar com SQLite

Na pasta `sistema-matricula-escolar`, execute:

```shell
mvn compile exec:java '-Dexec.mainClass=br.com.escola.App'
```

O arquivo `escola.db` será criado automaticamente na pasta de execução.
Execute o comando a partir da pasta `sistema-matricula-escolar`; o Maven compila a classe e configura o classpath das dependências JDBC.

## Configurar MySQL

Defina as variáveis de ambiente antes de iniciar a aplicação (exemplo em PowerShell):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/escola"
$env:DB_USER = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
```

Crie o banco `escola` no MySQL. O driver já é incluído pelo Maven; use o mesmo comando de execução acima. A tabela `alunos` é criada automaticamente.

O repositório também pode receber a URL e as credenciais diretamente no construtor `AlunoRepository(String jdbcUrl, String usuario, String senha)`.

## Testes

```powershell
mvn test
```

Os testes de persistência usam um banco SQLite temporário.
