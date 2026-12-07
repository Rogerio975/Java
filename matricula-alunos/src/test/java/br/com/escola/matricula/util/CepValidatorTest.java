package br.com.escola.matricula.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CepValidatorTest {

    @Test
    void aceitaCepComOuSemHifen() {
        assertTrue(CepValidator.isValido("12345-678"));
        assertTrue(CepValidator.isValido("12345678"));
    }

    @Test
    void rejeitaCepComQuantidadeIncorretaDeDigitos() {
        assertFalse(CepValidator.isValido("12345-67"));
        assertFalse(CepValidator.isValido("12345-6789"));
    }

    @Test
    void rejeitaFormatosInvalidos() {
        assertFalse(CepValidator.isValido("abc12345678"));
        assertFalse(CepValidator.isValido("1234-5678"));
    }

    @Test
    void formataCep() {
        assertEquals("12345-678", CepValidator.formatar("12345678"));
    }
}
