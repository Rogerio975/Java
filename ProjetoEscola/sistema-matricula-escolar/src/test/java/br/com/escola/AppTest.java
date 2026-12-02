package br.com.escola;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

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

            int primeiraMatricula = new AlunoRepository(database.toString()).registrar(aluno);
            int segundaMatricula = new AlunoRepository(database.toString()).registrar(
                    new Aluno("Bia", "11144477735", LocalDate.of(2001, 1, 10),
                            "bia@example.com", "Rua B"));

            assertTrue(primeiraMatricula > 0);
            assertEquals(primeiraMatricula + 1, segundaMatricula);
        } finally {
            Files.deleteIfExists(database);
        }
    }
}
