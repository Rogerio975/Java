package br.com.escola.matricula.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CpfValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"529.982.247-25", "52998224725", "111.444.777-35", "168.995.350-09"})
    void aceitaCpfsValidos(String cpf) {
        assertTrue(CpfValidator.isValido(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "529.982.247-24",   // segundo dígito errado
            "529.982.247-15",   // primeiro dígito errado
            "111.111.111-11",   // dígitos repetidos
            "000.000.000-00",
            "123",              // curto
            "529982247251",     // longo
            "abc.def.ghi-jk",
            ""
    })
    void rejeitaCpfsInvalidos(String cpf) {
        assertFalse(CpfValidator.isValido(cpf));
    }

    @Test
    void rejeitaNulo() {
        assertFalse(CpfValidator.isValido(null));
    }

    @Test
    void formataCpf() {
        assertEquals("529.982.247-25", CpfValidator.formatar("52998224725"));
    }

    @Test
    void removeMascara() {
        assertEquals("52998224725", CpfValidator.somenteDigitos("529.982.247-25"));
    }
}
