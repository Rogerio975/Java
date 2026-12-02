package br.com.escola;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
<<<<<<< HEAD
=======
import java.time.LocalDate;
>>>>>>> 157f46afcdf3c47860cddf24c9c4d2e146c236c4
import java.util.Optional;

public class AlunoRepository {
    private static final String URL_PADRAO = "jdbc:sqlite:escola.db";

    private final String jdbcUrl;
    private final String usuario;
    private final String senha;

    public AlunoRepository() throws SQLException {
        this(
                valorConfigurado("DB_URL", URL_PADRAO),
                valorConfigurado("DB_USER", ""),
                valorConfigurado("DB_PASSWORD", ""));
    }

    public AlunoRepository(String jdbcUrl, String usuario, String senha) throws SQLException {
        this.jdbcUrl = jdbcUrl;
        this.usuario = usuario;
        this.senha = senha;
        criarTabelaSeNecessario();
    }

    private static String valorConfigurado(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    private Connection conectar() throws SQLException {
        if (jdbcUrl.startsWith("jdbc:sqlite:")) {
            return DriverManager.getConnection(jdbcUrl);
        }
        return DriverManager.getConnection(jdbcUrl, usuario, senha);
    }

    private void criarTabelaSeNecessario() throws SQLException {
        String tipoMatricula = jdbcUrl.startsWith("jdbc:mysql:")
                ? "INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY"
                : "INTEGER PRIMARY KEY AUTOINCREMENT";
        String sql = "CREATE TABLE IF NOT EXISTS alunos ("
                + "matricula " + tipoMatricula + ", "
                + "nome VARCHAR(255) NOT NULL, "
                + "cpf VARCHAR(11) NOT NULL UNIQUE, "
                + "data_nascimento DATE NOT NULL, "
                + "email VARCHAR(255) NOT NULL, "
                + "endereco VARCHAR(500) NOT NULL)";

        try (Connection conexao = conectar();
             Statement statement = conexao.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public int registrar(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO alunos (nome, cpf, data_nascimento, email, endereco) "
                + "VALUES (?, ?, ?, ?, ?)";
<<<<<<< HEAD
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherDados(statement, aluno, 1);
=======
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, aluno.getNome());
            statement.setString(2, normalizarCpf(aluno.getCpf()));
            statement.setString(3, aluno.getDataNascimento().toString());
            statement.setString(4, aluno.getEmail());
            statement.setString(5, aluno.getEndereco());
>>>>>>> 157f46afcdf3c47860cddf24c9c4d2e146c236c4
            statement.executeUpdate();
            try (ResultSet chaves = statement.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
        }
        throw new SQLException("O banco não retornou o número da matrícula gerado.");
    }

    public Optional<Aluno> buscarPorMatricula(int matricula) throws SQLException {
<<<<<<< HEAD
        String sql = "SELECT nome, cpf, data_nascimento, email, endereco "
                + "FROM alunos WHERE matricula = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setInt(1, matricula);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? Optional.of(mapearAluno(resultado)) : Optional.empty();
            }
=======
        String sql = "SELECT matricula, nome, cpf, data_nascimento, email, endereco "
                + "FROM alunos WHERE matricula = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matricula);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapearAluno(result)) : Optional.empty();
            }
        }
    }

    public Optional<Aluno> buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT matricula, nome, cpf, data_nascimento, email, endereco "
                + "FROM alunos WHERE cpf = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cpf.replaceAll("\\D", ""));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapearAluno(result)) : Optional.empty();
            }
        }
    }

    public boolean atualizar(int matricula, Aluno aluno) throws SQLException {
        String sql = "UPDATE alunos SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, endereco = ? "
                + "WHERE matricula = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, aluno.getNome());
            statement.setString(2, normalizarCpf(aluno.getCpf()));
            statement.setString(3, aluno.getDataNascimento().toString());
            statement.setString(4, aluno.getEmail());
            statement.setString(5, aluno.getEndereco());
            statement.setInt(6, matricula);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean excluir(int matricula) throws SQLException {
        String sql = "DELETE FROM alunos WHERE matricula = ?";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, matricula);
            return statement.executeUpdate() > 0;
        }
    }

    private Aluno mapearAluno(ResultSet result) throws SQLException {
        return new Aluno(
                result.getInt("matricula"),
                result.getString("nome"),
                result.getString("cpf"),
                LocalDate.parse(result.getString("data_nascimento")),
                result.getString("email"),
                result.getString("endereco"));
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

    private void criarTabela() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS alunos ("
                + "matricula INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "cpf TEXT NOT NULL UNIQUE, "
                + "data_nascimento TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "endereco TEXT NOT NULL)";
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
>>>>>>> 157f46afcdf3c47860cddf24c9c4d2e146c236c4
        }
    }

    public Optional<Aluno> buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT nome, cpf, data_nascimento, email, endereco FROM alunos WHERE cpf = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setString(1, ValidadorCpf.normalizar(cpf));
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? Optional.of(mapearAluno(resultado)) : Optional.empty();
            }
        }
    }

    public Optional<Integer> buscarMatriculaPorCpf(String cpf) throws SQLException {
        String sql = "SELECT matricula FROM alunos WHERE cpf = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setString(1, ValidadorCpf.normalizar(cpf));
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? Optional.of(resultado.getInt("matricula")) : Optional.empty();
            }
        }
    }

    public boolean atualizar(int matricula, Aluno aluno) throws SQLException {
        String sql = "UPDATE alunos SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, endereco = ? "
                + "WHERE matricula = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            preencherDados(statement, aluno, 1);
            statement.setInt(6, matricula);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean excluir(int matricula) throws SQLException {
        String sql = "DELETE FROM alunos WHERE matricula = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setInt(1, matricula);
            return statement.executeUpdate() > 0;
        }
    }

    private static void preencherDados(PreparedStatement statement, Aluno aluno, int inicio)
            throws SQLException {
        statement.setString(inicio, aluno.getNome());
        statement.setString(inicio + 1, aluno.getCpf());
        statement.setDate(inicio + 2, Date.valueOf(aluno.getDataNascimento()));
        statement.setString(inicio + 3, aluno.getEmail());
        statement.setString(inicio + 4, aluno.getEndereco());
    }

    private static Aluno mapearAluno(ResultSet resultado) throws SQLException {
        return new Aluno(
                resultado.getString("nome"),
                resultado.getString("cpf"),
                resultado.getDate("data_nascimento").toLocalDate(),
                resultado.getString("email"),
                resultado.getString("endereco"));
    }
}
