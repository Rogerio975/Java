package br.com.escola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AlunoTest {
    @Test
    void validaCpfComDigitosCorretosERejeitaDigitosInvalidos() {
        assertTrue(ValidadorCpf.ehValido("529.982.247-25"));
        assertFalse(ValidadorCpf.ehValido("529.982.247-24"));
        assertFalse(ValidadorCpf.ehValido("111.111.111-11"));
    }

    @Test
    void normalizaCpfAoCriarAlunoECalculaIdade() {
        Aluno aluno = new Aluno(
                "Ana Silva",
                "529.982.247-25",
                LocalDate.of(2000, 6, 15),
                "ana@example.com",
                "Rua das Flores, 10");

        assertEquals("52998224725", aluno.getCpf());
        assertEquals(23, aluno.calcularIdade(LocalDate.of(2024, 6, 14)));
        assertEquals(24, aluno.calcularIdade(LocalDate.of(2024, 6, 15)));
    }

    @Test
    void naoPermiteCpfInvalidoNoCadastroDoAluno() {
        assertThrows(IllegalArgumentException.class, () -> new Aluno(
                "Ana Silva",
                "123",
                LocalDate.of(2000, 6, 15),
                "ana@example.com",
                "Rua das Flores, 10"));
    }
}
