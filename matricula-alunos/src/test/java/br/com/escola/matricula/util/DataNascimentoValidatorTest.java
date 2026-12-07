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
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(LocalDate.of(1906, 6, 14), REFERENCIA));
        assertEquals(IllegalArgumentException.class, exception.getClass());
    }

    @Test
    void rejeitaDataFutura() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(LocalDate.of(2026, 6, 16), REFERENCIA));
        assertEquals(IllegalArgumentException.class, exception.getClass());
    }

    @Test
    void rejeitaDataAusente() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> DataNascimentoValidator.validar(null, REFERENCIA));
        assertEquals(IllegalArgumentException.class, exception.getClass());
    }
}
