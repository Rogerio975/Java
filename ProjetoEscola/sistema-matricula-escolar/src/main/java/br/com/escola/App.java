package br.com.escola;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class App {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            registrarAluno(scanner);
        } catch (SQLException e) {
            System.err.println("Não foi possível salvar a matrícula no banco SQLite: " + e.getMessage());
        }
    }

    private static void registrarAluno(Scanner scanner) throws SQLException {
        System.out.println("=== Matrícula escolar ===");
        String nome = lerObrigatorio(scanner, "Nome: ");
        String cpf = lerCpf(scanner);
        LocalDate nascimento = lerDataNascimento(scanner);
        String email = lerEmail(scanner);
        String endereco = lerObrigatorio(scanner, "Endereço: ");

        Aluno aluno = new Aluno(nome, cpf, nascimento, email, endereco);
        AlunoRepository repository = new AlunoRepository();
        int matricula = repository.registrar(aluno);

        System.out.println();
        System.out.println("Matrícula realizada com sucesso!");
        System.out.println("Número da matrícula: " + matricula);
        System.out.println("Idade: " + aluno.calcularIdade(LocalDate.now()) + " anos");
    }

    private static String lerObrigatorio(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String valor = scanner.nextLine().trim();
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("Este campo é obrigatório.");
        }
    }

    private static String lerCpf(Scanner scanner) {
        while (true) {
            String cpf = lerObrigatorio(scanner, "CPF: ");
            if (ValidadorCpf.ehValido(cpf)) {
                return cpf.replaceAll("\\D", "");
            }
            System.out.println("CPF inválido. Confira os dígitos e tente novamente.");
        }
    }

    private static LocalDate lerDataNascimento(Scanner scanner) {
        while (true) {
            String valor = lerObrigatorio(scanner, "Data de nascimento (dd/MM/aaaa): ");
            try {
                LocalDate nascimento = LocalDate.parse(valor, DATE_FORMAT);
                if (nascimento.isAfter(LocalDate.now())) {
                    System.out.println("Data inválida. A data de nascimento não pode ser futura.");
                } else {
                    return nascimento;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Informe uma data existente no formato dd/MM/aaaa.");
            }
        }
    }

    private static String lerEmail(Scanner scanner) {
        while (true) {
            String email = lerObrigatorio(scanner, "E-mail: ");
            if (email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return email;
            }
            System.out.println("E-mail inválido.");
        }
    }
}
