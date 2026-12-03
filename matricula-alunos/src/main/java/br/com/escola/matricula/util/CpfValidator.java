package br.com.escola.matricula.util;

/**
 * Validação matemática de CPF (módulo 11) e utilitários de formatação.
 */
public final class CpfValidator {

    private CpfValidator() {
    }

    /** Remove tudo que não for dígito. Retorna string vazia para {@code null}. */
    public static String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    /**
     * Verifica se o CPF é válido: 11 dígitos, não pode ser uma sequência de dígitos
     * repetidos (ex.: 111.111.111-11) e os dois dígitos verificadores precisam conferir.
     * Aceita CPF com ou sem máscara.
     */
    public static boolean isValido(String cpf) {
        String digitos = somenteDigitos(cpf);

        if (digitos.length() != 11 || todosIguais(digitos)) {
            return false;
        }

        int dv1 = calcularDigito(digitos, 9);
        int dv2 = calcularDigito(digitos, 10);

        return dv1 == Character.getNumericValue(digitos.charAt(9))
                && dv2 == Character.getNumericValue(digitos.charAt(10));
    }

    /** Formata 11 dígitos como 000.000.000-00. Se não tiver 11 dígitos, devolve o valor original. */
    public static String formatar(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11) {
            return cpf;
        }
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    /**
     * Calcula um dígito verificador usando os {@code quantidade} primeiros dígitos.
     * Pesos: quantidade + 1 até 2 (10..2 para o primeiro DV, 11..2 para o segundo).
     */
    private static int calcularDigito(String digitos, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * (quantidade + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static boolean todosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }
}
