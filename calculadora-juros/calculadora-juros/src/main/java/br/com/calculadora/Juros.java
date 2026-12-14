package br.com.calculadora;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Regras de cálculo, sem dependência da interface. */
public final class Juros {

    public enum Unidade {
        MES("mês", 1), ANO("ano", 12);

        private final String nome;
        private final int meses;

        Unidade(String nome, int meses) {
            this.nome = nome;
            this.meses = meses;
        }

        public int meses() { return meses; }

        @Override
        public String toString() { return nome; }
    }

    /** Montantes ao fim de um período do prazo. */
    public record Linha(int periodo, BigDecimal montanteSimples, BigDecimal montanteComposto) { }

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal LIMITE = new BigDecimal("1000000000000000");
    private static final int PRAZO_MAXIMO_MESES = 1200;

    private Juros() { }

    /**
     * Calcula a evolução período a período.
     *
     * @param capital     valor inicial, maior que zero
     * @param taxaPct     taxa em porcentagem (ex.: 2 para 2%)
     * @param unidadeTaxa período da taxa (ao mês ou ao ano)
     * @param prazo       quantidade de períodos do prazo
     * @param unidadePrazo unidade do prazo (meses ou anos)
     */
    public static List<Linha> evolucao(BigDecimal capital, BigDecimal taxaPct, Unidade unidadeTaxa,
                                       int prazo, Unidade unidadePrazo) {
        if (capital.signum() <= 0) {
            throw new IllegalArgumentException("O capital deve ser maior que zero.");
        }
        if (taxaPct.signum() < 0 || taxaPct.compareTo(BigDecimal.valueOf(1000)) > 0) {
            throw new IllegalArgumentException("A taxa deve estar entre 0% e 1000%.");
        }
        if (prazo <= 0 || (long) prazo * unidadePrazo.meses() > PRAZO_MAXIMO_MESES) {
            throw new IllegalArgumentException("O prazo deve ser de 1 mês até 100 anos.");
        }

        BigDecimal i = taxaPct.divide(BigDecimal.valueOf(100), MC);
        List<Linha> linhas = new ArrayList<>(prazo);

        for (int p = 1; p <= prazo; p++) {
            int meses = p * unidadePrazo.meses();
            BigDecimal n = BigDecimal.valueOf(meses).divide(BigDecimal.valueOf(unidadeTaxa.meses()), MC);

            // Simples: M = C * (1 + i * n)
            BigDecimal simples = capital.multiply(BigDecimal.ONE.add(i.multiply(n)), MC);
            // Composto: M = C * (1 + i)^n
            BigDecimal composto = capital.multiply(fator(i, meses, unidadeTaxa), MC);

            if (simples.max(composto).compareTo(LIMITE) > 0) {
                throw new IllegalArgumentException("Resultado grande demais. Reduza a taxa ou o prazo.");
            }
            linhas.add(new Linha(p, arredondar(simples), arredondar(composto)));
        }
        return linhas;
    }

    private static BigDecimal fator(BigDecimal i, int meses, Unidade unidadeTaxa) {
        BigDecimal base = BigDecimal.ONE.add(i);
        if (meses % unidadeTaxa.meses() == 0) {
            return base.pow(meses / unidadeTaxa.meses(), MC);
        }
        // Expoente fracionário (taxa anual com prazo em meses): taxa equivalente
        double f = Math.pow(base.doubleValue(), (double) meses / unidadeTaxa.meses());
        return BigDecimal.valueOf(f);
    }

    private static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_EVEN);
    }
}
