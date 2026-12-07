package br.com.escola.matricula.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DataNascimentoValidatorTest {

    private static final LocalDate REFERENCIA = LocalDate.of(2026, 6, 15);

    @Test
    void calculaIdadeEmAnosCompletos() {
        assertEquals(26, DataNascimentoValidator.calcularIdade(
                LocalDate.of(2000, 6, 15), REFERENCIA));
        assertEquals(25, DataNascimentoValidator.calcularIdade(
                LocalDate.of(2000, 6, 16), REFERENCIA));
    }

    @Test
    void aceitaDataNoLimiteDeIdadeMaxima() {
        DataNascimentoValidator.validar(LocalDate.of(1906, 6, 15), REFERENCIA);
    }

    @Test
    void rejeitaDataAnteriorAoLimiteDeIdade() {
        assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(LocalDate.of(1906, 6, 14), REFERENCIA));
    }

    @Test
    void rejeitaDataFutura() {
        assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(LocalDate.of(2026, 6, 16), REFERENCIA));
    }

    @Test
    void rejeitaDataAusente() {
        assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(null, REFERENCIA));
    }
}
