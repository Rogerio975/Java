package br.com.escola.matricula.repository;

import br.com.escola.matricula.db.Conexao;
import br.com.escola.matricula.model.Aluno;
import br.com.escola.matricula.util.CpfValidator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso a dados da tabela {@code alunos} via JDBC puro (PreparedStatement em todas as consultas).
 * <p>
 * Número de matrícula: ano corrente + sequência de 6 dígitos gerada pelo PostgreSQL
 * (ex.: {@code 2026000001}). A sequência é global e garante unicidade mesmo com acessos concorrentes.
 */
public class AlunoRepository {

    private static final String SQL_SEQUENCIA =
            "CREATE SEQUENCE IF NOT EXISTS seq_matricula START 1 MAXVALUE 999999";

    private static final String SQL_TABELA = """
            CREATE TABLE IF NOT EXISTS alunos (
                id              BIGSERIAL    PRIMARY KEY,
                matricula       VARCHAR(10)  NOT NULL,
                nome            VARCHAR(150) NOT NULL,
                cpf             VARCHAR(11)  NOT NULL,
                data_nascimento DATE         NOT NULL,
                email           VARCHAR(150) NOT NULL,
                endereco        VARCHAR(255) NOT NULL,
                cep             VARCHAR(8),
                criado_em       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT uq_alunos_matricula UNIQUE (matricula),
                CONSTRAINT uq_alunos_cpf       UNIQUE (cpf),
                CONSTRAINT ck_alunos_cpf       CHECK (cpf ~ '^[0-9]{11}$'),
                CONSTRAINT ck_alunos_cep       CHECK (cep IS NULL OR cep ~ '^[0-9]{8}$')
            )""";

    private static final String SQL_ADICIONAR_CEP =
            "ALTER TABLE alunos ADD COLUMN IF NOT EXISTS cep VARCHAR(8) "
                    + "CHECK (cep IS NULL OR cep ~ '^[0-9]{8}$')";

    private static final String COLUNAS = "matricula, nome, cpf, data_nascimento, email, endereco, cep";

    private static final String SQL_INSERIR =
            "INSERT INTO alunos (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_BUSCAR_MATRICULA =
            "SELECT " + COLUNAS + " FROM alunos WHERE matricula = ?";

    private static final String SQL_BUSCAR_CPF =
            "SELECT " + COLUNAS + " FROM alunos WHERE cpf = ?";

    private static final String SQL_LISTAR =
            "SELECT " + COLUNAS + " FROM alunos ORDER BY nome, matricula";

    private static final String SQL_ATUALIZAR =
            "UPDATE alunos SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, endereco = ?, cep = ? "
                    + "WHERE matricula = ?";

    private static final String SQL_EXCLUIR = "DELETE FROM alunos WHERE matricula = ?";

    private static final String UNIQUE_VIOLATION = "23505";
    private static final String CONSTRAINT_CPF = "uq_alunos_cpf";

    /** Cria a sequência e a tabela caso ainda não existam. */
    public void inicializarEsquema() throws SQLException {
        try (Connection conn = Conexao.obter(); Statement st = conn.createStatement()) {
            st.execute(SQL_SEQUENCIA);
            st.execute(SQL_TABELA);
            st.execute(SQL_ADICIONAR_CEP);
        }
    }

    /**
     * Insere o aluno gerando automaticamente o número de matrícula, que é
     * atribuído ao próprio objeto recebido e devolvido.
     *
     * @throws CpfDuplicadoException se já existir aluno com o mesmo CPF
     */
    public Aluno inserir(Aluno aluno) throws SQLException, CpfDuplicadoException {
        try (Connection conn = Conexao.obter()) {
            if (existeCpf(conn, aluno.getCpf(), null)) {
                throw new CpfDuplicadoException(CpfValidator.formatar(aluno.getCpf()));
            }

            String matricula = gerarMatricula(conn);

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERIR)) {
                ps.setString(1, matricula);
                ps.setString(2, aluno.getNome());
                ps.setString(3, aluno.getCpf());
                ps.setObject(4, aluno.getDataNascimento());
                ps.setString(5, aluno.getEmail());
                ps.setString(6, aluno.getEndereco());
                ps.setString(7, aluno.getCep());
                ps.executeUpdate();
            } catch (SQLException e) {
                if (violouCpfUnico(e)) {
                    throw new CpfDuplicadoException(CpfValidator.formatar(aluno.getCpf()));
                }
                throw e;
            }

            aluno.setMatricula(matricula);
            return aluno;
        }
    }

    public Optional<Aluno> buscarPorMatricula(String matricula) throws SQLException {
        String chave = matricula == null ? "" : matricula.trim();
        try (Connection conn = Conexao.obter();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_MATRICULA)) {
            ps.setString(1, chave);
            return primeiro(ps);
        }
    }

    /** Aceita CPF com ou sem máscara. */
    public Optional<Aluno> buscarPorCpf(String cpf) throws SQLException {
        try (Connection conn = Conexao.obter();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_CPF)) {
            ps.setString(1, CpfValidator.somenteDigitos(cpf));
            return primeiro(ps);
        }
    }

    public List<Aluno> listarTodos() throws SQLException {
        List<Aluno> alunos = new ArrayList<>();
        try (Connection conn = Conexao.obter();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                alunos.add(mapear(rs));
            }
        }
        return alunos;
    }

    /**
     * Atualiza nome, CPF, data de nascimento, e-mail e endereço do aluno identificado pela
     * matrícula (que nunca é alterada).
     *
     * @return {@code true} se o aluno existia e foi atualizado
     * @throws CpfDuplicadoException se o novo CPF já pertence a outro aluno
     */
    public boolean atualizar(Aluno aluno) throws SQLException, CpfDuplicadoException {
        try (Connection conn = Conexao.obter()) {
            if (existeCpf(conn, aluno.getCpf(), aluno.getMatricula())) {
                throw new CpfDuplicadoException(CpfValidator.formatar(aluno.getCpf()));
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_ATUALIZAR)) {
                ps.setString(1, aluno.getNome());
                ps.setString(2, aluno.getCpf());
                ps.setObject(3, aluno.getDataNascimento());
                ps.setString(4, aluno.getEmail());
                ps.setString(5, aluno.getEndereco());
                ps.setString(6, aluno.getCep());
                ps.setString(7, aluno.getMatricula());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                if (violouCpfUnico(e)) {
                    throw new CpfDuplicadoException(CpfValidator.formatar(aluno.getCpf()));
                }
                throw e;
            }
        }
    }

    /** @return {@code true} se o aluno existia e foi excluído */
    public boolean excluirPorMatricula(String matricula) throws SQLException {
        try (Connection conn = Conexao.obter();
             PreparedStatement ps = conn.prepareStatement(SQL_EXCLUIR)) {
            ps.setString(1, matricula);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------ internos

    private String gerarMatricula(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT nextval('seq_matricula')")) {
            rs.next();
            return String.format("%d%06d", Year.now().getValue(), rs.getLong(1));
        }
    }

    private boolean existeCpf(Connection conn, String cpf, String matriculaIgnorada) throws SQLException {
        String sql = matriculaIgnorada == null
                ? "SELECT 1 FROM alunos WHERE cpf = ?"
                : "SELECT 1 FROM alunos WHERE cpf = ? AND matricula <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cpf);
            if (matriculaIgnorada != null) {
                ps.setString(2, matriculaIgnorada);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean violouCpfUnico(SQLException e) {
        return UNIQUE_VIOLATION.equals(e.getSQLState())
                && e.getMessage() != null
                && e.getMessage().contains(CONSTRAINT_CPF);
    }

    private Optional<Aluno> primeiro(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Aluno mapear(ResultSet rs) throws SQLException {
        return new Aluno(
                rs.getString("matricula"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getObject("data_nascimento", LocalDate.class),
                rs.getString("email"),
                rs.getString("endereco"),
                rs.getString("cep"));
    }
}
