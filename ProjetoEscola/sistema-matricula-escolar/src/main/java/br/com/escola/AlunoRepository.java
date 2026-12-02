package br.com.escola;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AlunoRepository {
    private final String url;

    public AlunoRepository() throws SQLException {
        this(Paths.get("escola.db").toAbsolutePath().toString());
    }

    AlunoRepository(String caminhoBanco) throws SQLException {
        this.url = "jdbc:sqlite:" + caminhoBanco;
        criarTabela();
    }

    public int registrar(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO alunos (nome, cpf, data_nascimento, email, endereco) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, aluno.getNome());
            statement.setString(2, aluno.getCpf());
            statement.setString(3, aluno.getDataNascimento().toString());
            statement.setString(4, aluno.getEmail());
            statement.setString(5, aluno.getEndereco());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("O SQLite não retornou o número da matrícula gerado.");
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
        }
    }
}
