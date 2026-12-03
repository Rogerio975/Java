package br.com.escola.matricula.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Leitura e validação de dados digitados no teclado.
 * <p>
 * Os métodos {@code lerXxx(atual)} repetem a pergunta até que o valor seja válido. Quando
 * {@code atual} não é {@code null} (modo edição), pressionar ENTER mantém o valor atual.
 */
public class Entrada {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Pattern NOME = Pattern.compile("^\\p{L}[\\p{L} .'-]{2,149}$");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private static final int IDADE_MAXIMA = 120;

    private final Scanner scanner;

    public Entrada(Scanner scanner) {
        this.scanner = scanner;
    }

    public static String formatarData(LocalDate data) {
        return FORMATO_DATA.format(data);
    }

    /** Lê uma linha já sem espaços nas pontas. Lança NoSuchElementException no fim da entrada. */
    public String lerLinha(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Lê um número inteiro; retorna -1 se o texto digitado não for um número. */
    public int lerOpcao(String prompt) {
        try {
            return Integer.parseInt(lerLinha(prompt));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public boolean confirmar(String prompt) {
        String resposta = lerLinha(prompt).toLowerCase();
        return resposta.equals("s") || resposta.equals("sim");
    }

    public String lerNome(String atual) {
        while (true) {
            String valor = ler("Nome completo", atual);
            if (valor.isEmpty() && atual != null) {
                return atual;
            }
            if (NOME.matcher(valor).matches()) {
                return valor;
            }
            System.out.println("  ✗ Nome inválido. Use de 3 a 150 caracteres (letras, espaços, . ' -).");
        }
    }

    /** @return o CPF somente com dígitos, já validado matematicamente */
    public String lerCpf(String atual) {
        while (true) {
            String valor = ler("CPF", atual == null ? null : CpfValidator.formatar(atual));
            if (valor.isEmpty() && atual != null) {
                return atual;
            }
            String digitos = CpfValidator.somenteDigitos(valor);
            if (CpfValidator.isValido(digitos)) {
                return digitos;
            }
            System.out.println("  ✗ CPF inválido (verifique os dígitos).");
        }
    }

    public LocalDate lerData(LocalDate atual) {
        while (true) {
            String valor = ler("Data de nascimento (dd/mm/aaaa)", atual == null ? null : formatarData(atual));
            if (valor.isEmpty() && atual != null) {
                return atual;
            }
            try {
                LocalDate data = LocalDate.parse(valor, FORMATO_DATA);
                LocalDate hoje = LocalDate.now();
                if (data.isAfter(hoje)) {
                    System.out.println("  ✗ A data de nascimento não pode estar no futuro.");
                } else if (data.isBefore(hoje.minusYears(IDADE_MAXIMA))) {
                    System.out.println("  ✗ Data de nascimento muito antiga (máximo de " + IDADE_MAXIMA + " anos).");
                } else {
                    return data;
                }
            } catch (DateTimeParseException e) {
                System.out.println("  ✗ Data inválida. Use o formato dd/mm/aaaa (ex.: 25/12/2005).");
            }
        }
    }

    public String lerEmail(String atual) {
        while (true) {
            String valor = ler("E-mail", atual);
            if (valor.isEmpty() && atual != null) {
                return atual;
            }
            if (valor.length() <= 150 && EMAIL.matcher(valor).matches()) {
                return valor;
            }
            System.out.println("  ✗ E-mail inválido (ex.: nome@dominio.com).");
        }
    }

    public String lerEndereco(String atual) {
        while (true) {
            String valor = ler("Endereço (rua, número, bairro, cidade/UF)", atual);
            if (valor.isEmpty() && atual != null) {
                return atual;
            }
            if (valor.length() >= 5 && valor.length() <= 255) {
                return valor;
            }
            System.out.println("  ✗ Endereço inválido. Informe de 5 a 255 caracteres.");
        }
    }

    private String ler(String rotulo, String atualExibicao) {
        String sufixo = atualExibicao == null ? "" : " [" + atualExibicao + "]";
        return lerLinha(rotulo + sufixo + ": ");
    }
}
