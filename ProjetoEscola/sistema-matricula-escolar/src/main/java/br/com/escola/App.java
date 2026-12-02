package br.com.escola;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.Scanner;

public class App {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            executarMenu(scanner);
        } catch (SQLException e) {
            System.err.println("Não foi possível acessar o banco SQLite: " + e.getMessage());
        }
    }

    private static void executarMenu(Scanner scanner) throws SQLException {
        AlunoRepository repository = new AlunoRepository();
        while (scanner.hasNextLine()) {
            System.out.println();
            System.out.println("=== Sistema de matrícula escolar ===");
            System.out.println("1. Matricular aluno");
            System.out.println("2. Buscar por matrícula");
            System.out.println("3. Buscar por CPF");
            System.out.println("4. Editar dados do aluno");
            System.out.println("5. Excluir aluno");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1":
                    registrarAluno(scanner, repository);
                    break;
                case "2":
                    buscarPorMatricula(scanner, repository);
                    break;
                case "3":
                    buscarPorCpf(scanner, repository);
                    break;
                case "4":
                    editarAluno(scanner, repository);
                    break;
                case "5":
                    excluirAluno(scanner, repository);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void registrarAluno(Scanner scanner, AlunoRepository repository) throws SQLException {
        System.out.println("--- Nova matrícula ---");
        Aluno aluno = lerDadosAluno(scanner);
        int matricula = repository.registrar(aluno);

        System.out.println("Matrícula realizada com sucesso!");
        System.out.println("Número da matrícula: " + matricula);
        System.out.println("Idade: " + aluno.calcularIdade(LocalDate.now()) + " anos");
    }

    private static Aluno lerDadosAluno(Scanner scanner) {
        String nome = lerObrigatorio(scanner, "Nome: ");
        String cpf = lerCpf(scanner);
        LocalDate nascimento = lerDataNascimento(scanner);
        String email = lerEmail(scanner);
        String endereco = lerObrigatorio(scanner, "Endereço: ");
        return new Aluno(nome, cpf, nascimento, email, endereco);
    }

    private static void buscarPorMatricula(Scanner scanner, AlunoRepository repository) throws SQLException {
        int matricula = lerMatricula(scanner);
        exibirResultado(repository.buscarPorMatricula(matricula));
    }

    private static void buscarPorCpf(Scanner scanner, AlunoRepository repository) throws SQLException {
        String cpf = lerCpf(scanner);
        exibirResultado(repository.buscarPorCpf(cpf));
    }

    private static void editarAluno(Scanner scanner, AlunoRepository repository) throws SQLException {
        int matricula = lerMatricula(scanner);
        Optional<Aluno> alunoAtual = repository.buscarPorMatricula(matricula);
        if (!alunoAtual.isPresent()) {
            System.out.println("Nenhum aluno encontrado para a matrícula informada.");
            return;
        }

        System.out.println("Dados atuais:");
        exibirAluno(alunoAtual.get());
        System.out.println("Informe os novos dados:");
        Aluno alunoAtualizado = lerDadosAluno(scanner);
        if (repository.atualizar(matricula, alunoAtualizado)) {
            System.out.println("Dados do aluno atualizados com sucesso.");
        } else {
            System.out.println("O aluno não foi encontrado; nenhum dado foi alterado.");
        }
    }

    private static void excluirAluno(Scanner scanner, AlunoRepository repository) throws SQLException {
        int matricula = lerMatricula(scanner);
        Optional<Aluno> aluno = repository.buscarPorMatricula(matricula);
        if (!aluno.isPresent()) {
            System.out.println("Nenhum aluno encontrado para a matrícula informada.");
            return;
        }

        exibirAluno(aluno.get());
        System.out.print("Confirma a exclusão? (s/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        if (repository.excluir(matricula)) {
            System.out.println("Aluno excluído com sucesso.");
        } else {
            System.out.println("O aluno não foi encontrado; nenhum registro foi excluído.");
        }
    }

    private static void exibirResultado(Optional<Aluno> resultado) {
        if (resultado.isPresent()) {
            exibirAluno(resultado.get());
        } else {
            System.out.println("Aluno não encontrado.");
        }
    }

    private static void exibirAluno(Aluno aluno) {
        System.out.println("Matrícula: " + aluno.getMatricula());
        System.out.println("Nome: " + aluno.getNome());
        System.out.println("CPF: " + aluno.getCpf());
        System.out.println("Data de nascimento: " + aluno.getDataNascimento().format(DATE_FORMAT));
        System.out.println("Idade: " + aluno.calcularIdade(LocalDate.now()) + " anos");
        System.out.println("E-mail: " + aluno.getEmail());
        System.out.println("Endereço: " + aluno.getEndereco());
    }

    private static int lerMatricula(Scanner scanner) {
        while (true) {
            String valor = lerObrigatorio(scanner, "Número da matrícula: ");
            try {
                int matricula = Integer.parseInt(valor);
                if (matricula > 0) {
                    return matricula;
                }
            } catch (NumberFormatException e) {
                System.out.println("Informe um número de matrícula válido.");
                continue;
            }
            System.out.println("A matrícula deve ser maior que zero.");
        }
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
