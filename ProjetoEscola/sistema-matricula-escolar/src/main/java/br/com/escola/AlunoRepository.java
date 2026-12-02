package br.com.escola;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherDados(statement, aluno, 1);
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
        String sql = "SELECT matricula, nome, cpf, data_nascimento, email, endereco "
                + "FROM alunos WHERE matricula = ?";
        try (Connection conexao = conectar();
             PreparedStatement statement = conexao.prepareStatement(sql)) {
            statement.setInt(1, matricula);
            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next() ? Optional.of(mapearAluno(resultado)) : Optional.empty();
            }
        }
    }

    public Optional<Aluno> buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT matricula, nome, cpf, data_nascimento, email, endereco FROM alunos WHERE cpf = ?";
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
                resultado.getInt("matricula"),
                resultado.getString("nome"),
                resultado.getString("cpf"),
                resultado.getDate("data_nascimento").toLocalDate(),
                resultado.getString("email"),
                resultado.getString("endereco"));
    }

}
