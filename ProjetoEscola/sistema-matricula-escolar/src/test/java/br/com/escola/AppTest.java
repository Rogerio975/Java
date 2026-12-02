package br.com.escola;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class AppTest {
    @Test
    public void validatesCpfCheckDigits() {
        assertTrue(ValidadorCpf.ehValido("529.982.247-25"));
        assertFalse(ValidadorCpf.ehValido("529.982.247-26"));
        assertFalse(ValidadorCpf.ehValido("111.111.111-11"));
    }

    @Test
    public void calculatesAgeConsideringWhetherBirthdayHasPassed() {
        Aluno aluno = new Aluno("Ana", "52998224725", LocalDate.of(2000, 6, 15),
                "ana@example.com", "Rua A");

        assertEquals(24, aluno.calcularIdade(LocalDate.of(2025, 6, 14)));
        assertEquals(25, aluno.calcularIdade(LocalDate.of(2025, 6, 15)));
    }

    @Test
    public void persistsStudentsAndGeneratesIncreasingEnrollmentNumbers() throws Exception {
        Path database = Files.createTempFile("matriculas", ".db");
        try {
            Aluno aluno = new Aluno("Ana", "52998224725", LocalDate.of(2000, 6, 15),
                    "ana@example.com", "Rua A");

            AlunoRepository repository = new AlunoRepository(
                    "jdbc:sqlite:" + database,
                    "",
                    "");
            int primeiraMatricula = repository.registrar(aluno);
            int segundaMatricula = repository.registrar(
                    new Aluno("Bia", "11144477735", LocalDate.of(2001, 1, 10),
                            "bia@example.com", "Rua B"));

            assertTrue(primeiraMatricula > 0);
            assertEquals(primeiraMatricula + 1, segundaMatricula);
        } finally {
            Files.deleteIfExists(database);
        }
    }

    @Test
    public void searchesUpdatesAndDeletesStudents() throws Exception {
        Path database = Files.createTempFile("matriculas-crud", ".db");
        try {
            AlunoRepository repository = new AlunoRepository(
                    "jdbc:sqlite:" + database,
                    "",
                    "");
            int matricula = repository.registrar(new Aluno("Ana", "529.982.247-25",
                    LocalDate.of(2000, 6, 15), "ana@example.com", "Rua A"));

            Optional<Aluno> encontradoPorMatricula = repository.buscarPorMatricula(matricula);
            Optional<Aluno> encontradoPorCpf = repository.buscarPorCpf("529.982.247-25");
            assertTrue(encontradoPorMatricula.isPresent());
            assertTrue(encontradoPorCpf.isPresent());
            assertEquals(Integer.valueOf(matricula), encontradoPorCpf.get().getMatricula());
            assertEquals("Ana", encontradoPorMatricula.get().getNome());

            Aluno atualizado = new Aluno("Ana Souza", "11144477735",
                    LocalDate.of(2000, 6, 15), "ana.souza@example.com", "Rua B");
            assertTrue(repository.atualizar(matricula, atualizado));
            assertFalse(repository.buscarPorCpf("52998224725").isPresent());
            assertEquals("Ana Souza", repository.buscarPorCpf("11144477735").get().getNome());

            assertTrue(repository.excluir(matricula));
            assertFalse(repository.buscarPorMatricula(matricula).isPresent());
            assertFalse(repository.excluir(matricula));
        } finally {
            Files.deleteIfExists(database);
        }
    }
}
