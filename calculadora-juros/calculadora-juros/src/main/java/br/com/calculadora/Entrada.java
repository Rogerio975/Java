package br.com.calculadora;

import java.math.BigDecimal;

/** Leitura de números digitados no padrão brasileiro. */
public final class Entrada {

    private Entrada() { }

    /** Valor em reais: aceita "1.500", "1.500,75", "1500,75" e "1500.75". */
    public static BigDecimal dinheiro(String texto) {
        String t = limpar(texto, "o capital");
        if (t.matches("\\d{1,3}(\\.\\d{3})+")) {
            t = t.replace(".", "");
        }
        return numero(t, "Capital inválido.");
    }

    /** Taxa em %: ponto ou vírgula são sempre decimais ("1.125" = 1,125%). */
    public static BigDecimal taxa(String texto) {
        return numero(limpar(texto, "a taxa"), "Taxa inválida.");
    }

    public static int prazo(String texto) {
        String t = limpar(texto, "o prazo");
        if (!t.matches("\\d{1,4}")) {
            throw new IllegalArgumentException("O prazo deve ser um número inteiro.");
        }
        return Integer.parseInt(t);
    }

    private static String limpar(String texto, String campo) {
        String t = texto == null ? "" : texto.replace("R$", "").replace("%", "").replaceAll("\\s", "");
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Informe " + campo + ".");
        }
        return t;
    }

    private static BigDecimal numero(String t, String erro) {
        if (t.contains(",")) {
            t = t.replace(".", "").replace(',', '.');
        }
        if (!t.matches("\\d{1,15}(\\.\\d{1,8})?")) {
            throw new IllegalArgumentException(erro);
        }
        return new BigDecimal(t);
    }
}
