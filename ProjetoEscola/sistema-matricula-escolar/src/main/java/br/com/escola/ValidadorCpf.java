package br.com.escola;

public final class ValidadorCpf {
    private ValidadorCpf() {
    }

    public static boolean ehValido(String cpf) {
        if (cpf == null) {
            return false;
        }
        String numeros = cpf.replaceAll("\\D", "");
        if (numeros.length() != 11 || numeros.chars().distinct().count() == 1) {
            return false;
        }

        int primeiroDigito = calcularDigito(numeros, 9);
        int segundoDigito = calcularDigito(numeros, 10);
        return numeros.charAt(9) - '0' == primeiroDigito
                && numeros.charAt(10) - '0' == segundoDigito;
    }

    public static String normalizar(String cpf) {
        if (!ehValido(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        return cpf.replaceAll("\\D", "");
    }

    private static int calcularDigito(String cpf, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (cpf.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
