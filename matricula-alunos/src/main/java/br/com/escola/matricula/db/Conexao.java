package br.com.escola.matricula.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões JDBC com o PostgreSQL.
 * <p>
 * A configuração vem de variáveis de ambiente (com valores padrão para desenvolvimento local):
 * <ul>
 *   <li>{@code DB_URL} (padrão: jdbc:postgresql://localhost:5432/escola)</li>
 *   <li>{@code DB_USER} (padrão: postgres)</li>
 *   <li>{@code DB_PASSWORD} (padrão: postgres)</li>
 * </ul>
 */
public final class Conexao {

    private static final String URL = env("DB_URL", "jdbc:postgresql://localhost:5432/escola");
    private static final String USUARIO = env("DB_USER", "postgres");
    private static final String SENHA = env("DB_PASSWORD", "Salvador@2026");

    private Conexao() {
    }

    public static Connection obter() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static String getUrl() {
        return URL;
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }
}
