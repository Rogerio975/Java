package br.com.escola.matricula.util;

import java.time.LocalDate;
import java.time.Period;

public final class DataNascimentoValidator {

    private static final int IDADE_MAXIMA = 120;

    private DataNascimentoValidator() {
    }

    public static void validar(LocalDate nascimento) {
        validar(nascimento, LocalDate.now());
    }

    static void validar(LocalDate nascimento, LocalDate referencia) {
        if (nascimento == null) {
            throw new IllegalArgumentException("Informe a data de nascimento.");
        }
        if (nascimento.isAfter(referencia)) {
            throw new IllegalArgumentException("A data de nascimento não pode estar no futuro.");
        }
        if (nascimento.isBefore(referencia.minusYears(IDADE_MAXIMA))) {
            throw new IllegalArgumentException("A idade máxima permitida é de 120 anos.");
        }
    }

    public static int calcularIdade(LocalDate nascimento) {
        return calcularIdade(nascimento, LocalDate.now());
    }

    static int calcularIdade(LocalDate nascimento, LocalDate referencia) {
        validar(nascimento, referencia);
        return Period.between(nascimento, referencia).getYears();
    }
}
