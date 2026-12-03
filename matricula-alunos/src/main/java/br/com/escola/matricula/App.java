package br.com.escola.matricula;

import br.com.escola.matricula.db.Conexao;
import br.com.escola.matricula.model.Aluno;
import br.com.escola.matricula.repository.AlunoRepository;
import br.com.escola.matricula.repository.CpfDuplicadoException;
import br.com.escola.matricula.util.CpfValidator;
import br.com.escola.matricula.util.Entrada;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

/**
 * Aplicação de console para matrícula de alunos (cadastro, busca, edição e exclusão).
 */
public class App {

    private final Entrada entrada = new Entrada(new Scanner(System.in, StandardCharsets.UTF_8));
    private final AlunoRepository repository = new AlunoRepository();

    public static void main(String[] args) {
        new App().executar();
    }

    private void executar() {
        System.out.println("=== SISTEMA DE MATRÍCULA DE ALUNOS ===");

        try {
            repository.inicializarEsquema();
        } catch (SQLException e) {
            System.err.println("Não foi possível conectar ao banco (" + Conexao.getUrl() + "): " + e.getMessage());
            System.err.println("Verifique se o PostgreSQL está ativo e as variáveis DB_URL, DB_USER e DB_PASSWORD.");
            System.exit(1);
        }

        try {
            boolean continuar = true;
            while (continuar) {
                exibirMenu();
                continuar = tratarOpcao(entrada.lerOpcao("Escolha uma opção: "));
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
        }

        System.out.println("Até logo!");
    }

    // ------------------------------------------------------------------ menu

    private void exibirMenu() {
        System.out.println();
        System.out.println("------------- MENU -------------");
        System.out.println(" 1 - Cadastrar aluno");
        System.out.println(" 2 - Buscar por matrícula");
        System.out.println(" 3 - Buscar por CPF");
        System.out.println(" 4 - Listar alunos");
        System.out.println(" 5 - Editar dados do aluno");
        System.out.println(" 6 - Excluir aluno");
        System.out.println(" 0 - Sair");
        System.out.println("--------------------------------");
    }

    /** @return {@code false} quando o usuário escolheu sair */
    private boolean tratarOpcao(int opcao) {
        try {
            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> buscarPorMatricula();
                case 3 -> buscarPorCpf();
                case 4 -> listar();
                case 5 -> editar();
                case 6 -> excluir();
                case 0 -> {
                    return false;
                }
                default -> System.out.println("Opção inválida.");
            }
        } catch (CpfDuplicadoException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("✗ Erro de banco de dados: " + e.getMessage());
        }
        return true;
    }

    // ------------------------------------------------------------------ operações

    private void cadastrar() throws SQLException, CpfDuplicadoException {
        System.out.println("\n--- Matrícula de novo aluno ---");

        String nome = entrada.lerNome(null);
        String cpf = entrada.lerCpf(null);
        LocalDate dataNascimento = entrada.lerData(null);
        System.out.println("  Idade: " + Period.between(dataNascimento, LocalDate.now()).getYears() + " anos");
        String email = entrada.lerEmail(null);
        String endereco = entrada.lerEndereco(null);

        Aluno aluno = repository.inserir(new Aluno(nome, cpf, dataNascimento, email, endereco));

        System.out.println("\n✓ Aluno matriculado com sucesso!");
        exibir(aluno);
    }

    private void buscarPorMatricula() throws SQLException {
        String matricula = CpfValidator.somenteDigitos(entrada.lerLinha("Número da matrícula: "));
        Optional<Aluno> aluno = repository.buscarPorMatricula(matricula);

        if (aluno.isPresent()) {
            exibir(aluno.get());
        } else {
            System.out.println("Nenhum aluno encontrado com essa matrícula.");
        }
    }

    private void buscarPorCpf() throws SQLException {
        String cpf = entrada.lerLinha("CPF: ");
        if (!CpfValidator.isValido(cpf)) {
            System.out.println("✗ CPF inválido.");
            return;
        }

        Optional<Aluno> aluno = repository.buscarPorCpf(cpf);
        if (aluno.isPresent()) {
            exibir(aluno.get());
        } else {
            System.out.println("Nenhum aluno encontrado com esse CPF.");
        }
    }

    private void listar() throws SQLException {
        List<Aluno> alunos = repository.listarTodos();

        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
            return;
        }

        System.out.println();
        System.out.printf("%-12s %-38s %-15s %s%n", "MATRÍCULA", "NOME", "CPF", "IDADE");
        System.out.println("-".repeat(75));
        for (Aluno a : alunos) {
            System.out.printf("%-12s %-38s %-15s %d%n",
                    a.getMatricula(), truncar(a.getNome(), 38), CpfValidator.formatar(a.getCpf()), a.getIdade());
        }
        System.out.println("-".repeat(75));
        System.out.println(alunos.size() + " aluno(s).");
    }

    private void editar() throws SQLException, CpfDuplicadoException {
        System.out.println("\n--- Editar aluno ---");

        Optional<Aluno> encontrado = localizarAluno();
        if (encontrado.isEmpty()) {
            return;
        }

        Aluno aluno = encontrado.get();
        exibir(aluno);
        System.out.println("Pressione ENTER para manter o valor atual de cada campo.");

        aluno.setNome(entrada.lerNome(aluno.getNome()));
        aluno.setCpf(entrada.lerCpf(aluno.getCpf()));
        aluno.setDataNascimento(entrada.lerData(aluno.getDataNascimento()));
        aluno.setEmail(entrada.lerEmail(aluno.getEmail()));
        aluno.setEndereco(entrada.lerEndereco(aluno.getEndereco()));

        if (!entrada.confirmar("Salvar alterações? (s/N): ")) {
            System.out.println("Edição cancelada.");
            return;
        }

        if (repository.atualizar(aluno)) {
            System.out.println("\n✓ Dados atualizados com sucesso!");
            exibir(aluno);
        } else {
            System.out.println("✗ O aluno não existe mais no banco de dados.");
        }
    }

    private void excluir() throws SQLException {
        System.out.println("\n--- Excluir aluno ---");

        Optional<Aluno> encontrado = localizarAluno();
        if (encontrado.isEmpty()) {
            return;
        }

        Aluno aluno = encontrado.get();
        exibir(aluno);

        if (!entrada.confirmar("Confirma a exclusão DEFINITIVA deste aluno? (s/N): ")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        if (repository.excluirPorMatricula(aluno.getMatricula())) {
            System.out.println("✓ Aluno excluído com sucesso.");
        } else {
            System.out.println("✗ O aluno não existe mais no banco de dados.");
        }
    }

    // ------------------------------------------------------------------ auxiliares

    /**
     * Pede a matrícula ou o CPF. Com 11 dígitos é tratado como CPF; caso contrário, como matrícula
     * (que tem 10 dígitos: ano + sequência de 6 dígitos).
     */
    private Optional<Aluno> localizarAluno() throws SQLException {
        String identificador = CpfValidator.somenteDigitos(
                entrada.lerLinha("Informe a matrícula ou o CPF do aluno: "));

        Optional<Aluno> aluno = identificador.length() == 11
                ? repository.buscarPorCpf(identificador)
                : repository.buscarPorMatricula(identificador);

        if (aluno.isEmpty()) {
            System.out.println("Nenhum aluno encontrado.");
        }
        return aluno;
    }

    private void exibir(Aluno aluno) {
        System.out.println("--------------------------------------------");
        System.out.println("Matrícula.....: " + aluno.getMatricula());
        System.out.println("Nome..........: " + aluno.getNome());
        System.out.println("CPF...........: " + CpfValidator.formatar(aluno.getCpf()));
        System.out.println("Nascimento....: " + Entrada.formatarData(aluno.getDataNascimento())
                + " (" + aluno.getIdade() + " anos)");
        System.out.println("E-mail........: " + aluno.getEmail());
        System.out.println("Endereço......: " + aluno.getEndereco());
        System.out.println("--------------------------------------------");
    }

    private static String truncar(String texto, int limite) {
        return texto.length() <= limite ? texto : texto.substring(0, limite - 1) + "…";
    }
}
