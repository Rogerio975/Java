package br.com.login;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

final class PasswordResetApi {

    private static final String BASE_URL_VARIABLE = "LOGIN_API_BASE_URL";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

    private final HttpClient client;
    private final URI baseUri;

    private PasswordResetApi(String baseUrl) {
        this.baseUri = validarBaseUrl(baseUrl);
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    static PasswordResetApi fromEnvironment() {
        String baseUrl = System.getenv(BASE_URL_VARIABLE);
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(
                    "Configure a variável de ambiente " + BASE_URL_VARIABLE + ".");
        }
        return new PasswordResetApi(baseUrl);
    }

    void solicitarCodigo(String email) throws IOException, InterruptedException {
        enviar("auth/password-reset/request",
                "{\"email\":" + jsonString(email) + "}");
    }

    void confirmarRedefinicao(String email, String codigo, String novaSenha)
            throws IOException, InterruptedException {
        enviar("auth/password-reset/confirm",
                "{\"email\":" + jsonString(email)
                        + ",\"token\":" + jsonString(codigo)
                        + ",\"newPassword\":" + jsonString(novaSenha) + "}");
    }

    private void enviar(String caminho, String corpo) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(caminho))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(corpo, StandardCharsets.UTF_8))
                .build();

        HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new ApiException(response.statusCode());
        }
    }

    private static URI validarBaseUrl(String valor) {
        URI uri;
        try {
            uri = URI.create(valor.trim());
        } catch (IllegalArgumentException erro) {
            throw new IllegalArgumentException(BASE_URL_VARIABLE + " não contém uma URL válida.", erro);
        }

        String esquema = uri.getScheme();
        String host = uri.getHost();
        if (esquema == null || host == null
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null
                || (!esquema.equalsIgnoreCase("https") && !esquema.equalsIgnoreCase("http"))) {
            throw new IllegalArgumentException(
                    BASE_URL_VARIABLE + " deve ser uma URL HTTP(S) sem credenciais, query ou fragmento.");
        }

        String hostNormalizado = host.toLowerCase(Locale.ROOT);
        boolean loopback = hostNormalizado.equals("localhost")
                || hostNormalizado.equals("127.0.0.1")
                || hostNormalizado.equals("::1");
        if (esquema.equalsIgnoreCase("http") && !loopback) {
            throw new IllegalArgumentException("Use HTTPS para a API fora de localhost.");
        }

        String base = uri.toString().replaceAll("/+$", "");
        return URI.create(base + "/");
    }

    private static String jsonString(String valor) {
        StringBuilder json = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);
            switch (caractere) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\b' -> json.append("\\b");
                case '\f' -> json.append("\\f");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (caractere < 0x20) {
                        json.append("\\u00")
                                .append(Character.forDigit((caractere >> 4) & 0xF, 16))
                                .append(Character.forDigit(caractere & 0xF, 16));
                    } else {
                        json.append(caractere);
                    }
                }
            }
        }
        return json.append('"').toString();
    }

    static final class ApiException extends IOException {
        private static final long serialVersionUID = 1L;
        private final int statusCode;

        ApiException(int statusCode) {
            super("A API respondeu HTTP " + statusCode + ".");
            this.statusCode = statusCode;
        }

        int getStatusCode() {
            return statusCode;
        }
    }
}
