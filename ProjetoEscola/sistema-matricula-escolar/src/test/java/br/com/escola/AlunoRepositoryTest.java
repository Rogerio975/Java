package br.com.escola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AlunoRepositoryTest {
    @TempDir
    Path pastaTemporaria;

    @Test
    void registraBuscaAtualizaEExcluiAluno() throws Exception {
        AlunoRepository repository = new AlunoRepository(
                "jdbc:sqlite:" + pastaTemporaria.resolve("teste.db"),
                "",
                "");
        Aluno original = criarAluno("Ana Silva", "52998224725");

        int matricula = repository.registrar(original);
        assertTrue(matricula > 0);
        assertEquals("Ana Silva", repository.buscarPorMatricula(matricula).orElseThrow().getNome());
        assertEquals("Ana Silva", repository.buscarPorCpf("529.982.247-25").orElseThrow().getNome());
        assertEquals(matricula, repository.buscarMatriculaPorCpf("529.982.247-25").orElseThrow());

        int outraMatricula = repository.registrar(criarAluno("João Lima", "93541134780"));
        assertTrue(outraMatricula > matricula);

        Aluno atualizado = criarAluno("Ana Souza", "11144477735");
        assertTrue(repository.atualizar(matricula, atualizado));
        assertEquals("Ana Souza", repository.buscarPorMatricula(matricula).orElseThrow().getNome());
        assertEquals(matricula, repository.buscarMatriculaPorCpf("11144477735").orElseThrow());

        assertTrue(repository.excluir(matricula));
        assertFalse(repository.buscarPorMatricula(matricula).isPresent());
        assertFalse(repository.excluir(matricula));
    }

    private static Aluno criarAluno(String nome, String cpf) {
        return new Aluno(
                nome,
                cpf,
                LocalDate.of(2001, 3, 5),
                "aluno@example.com",
                "Rua Central, 25");
    }
}
