package br.com.escola.matricula.util;

public final class CepValidator {

    private CepValidator() {
    }

    public static String somenteDigitos(String cep) {
        return cep == null ? "" : cep.replaceAll("\\D", "");
    }

    public static boolean isValido(String cep) {
        return cep != null && (cep.matches("\\d{8}") || cep.matches("\\d{5}-\\d{3}"));
    }

    public static String formatar(String cep) {
        String digitos = somenteDigitos(cep);
        if (digitos.length() != 8) {
            return cep == null ? "" : cep;
        }
        return digitos.substring(0, 5) + "-" + digitos.substring(5);
    }
}
