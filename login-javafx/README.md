# Tela de Login (JavaFX)

Requisitos: JDK 17 ou superior e Maven.

    mvn javafx:run

Arquivos:

- src/main/java/br/com/login/LoginApp.java  (tela e validação)
- src/main/resources/style.css              (tema escuro)

A autenticação real deve ser implementada no método entrar().

## Recuperação de senha

A tela usa a variável de ambiente `LOGIN_API_BASE_URL` para acessar a API. Em
desenvolvimento, um endereço HTTP em `localhost` é permitido; para outros hosts,
configure uma URL HTTPS. O servidor envia o código por e-mail — o cliente JavaFX
não acessa SMTP diretamente.

O cliente espera este contrato REST:

- `POST /auth/password-reset/request` com `{"email":"..."}`. A API envia um
  código de uso único ao e-mail cadastrado e responde com HTTP 200 ou 202 sem
  revelar se a conta existe.
- `POST /auth/password-reset/confirm` com
  `{"email":"...","token":"...","newPassword":"..."}`. A API valida o código,
  sua validade e uso único, atualiza a senha e responde com HTTP 200 ou 204.

O servidor deve limitar tentativas, expirar e invalidar códigos após o uso,
armazenar senhas com hash apropriado e nunca registrar senhas ou códigos em logs.
O login deste projeto ainda não está integrado à API.
