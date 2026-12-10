package br.com.login;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class LoginApp extends Application {

    private final TextField campoUsuario = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label mensagem = new Label();
    private Scene telaLogin;

    @Override
    public void start(Stage stage) {
        telaLogin = criarTelaLogin(stage);
        stage.setTitle("Login");
        stage.setScene(telaLogin);
        stage.setMinWidth(420);
        stage.setMinHeight(540);
        stage.show();
        campoUsuario.requestFocus();
    }

    private Scene criarTelaLogin(Stage stage) {
        Label titulo = new Label("Acesso ao Sistema");
        titulo.getStyleClass().add("titulo");

        Label subtitulo = new Label("Informe suas credenciais para continuar");
        subtitulo.getStyleClass().add("subtitulo");

        campoUsuario.setPromptText("Digite seu usuário");
        campoSenha.setPromptText("Digite sua senha");

        Label rotuloUsuario = new Label("Usuário");
        rotuloUsuario.setLabelFor(campoUsuario);
        Label rotuloSenha = new Label("Senha");
        rotuloSenha.setLabelFor(campoSenha);

        Button botaoEntrar = new Button("Entrar");
        botaoEntrar.setDefaultButton(true); // Enter aciona o login
        botaoEntrar.setMaxWidth(Double.MAX_VALUE);
        botaoEntrar.setOnAction(e -> entrar());

        Hyperlink linkSenha = new Hyperlink("Clique aqui se esqueceu a senha.");
        linkSenha.setOnAction(e -> stage.setScene(criarTelaRedefinicao(stage)));

        Hyperlink linkCadastro = new Hyperlink("Não é cadastrado? Clique aqui!");
        linkCadastro.setOnAction(e -> informar(stage, "Cadastro",
                "A tela de cadastro ainda não foi implementada."));

        mensagem.getStyleClass().add("erro");
        mensagem.setWrapText(true);

        VBox links = new VBox(4, linkSenha, linkCadastro);
        links.setAlignment(Pos.CENTER);

        VBox cartao = new VBox(8,
                titulo, subtitulo,
                rotuloUsuario, campoUsuario,
                rotuloSenha, campoSenha,
                mensagem, botaoEntrar, links);
        cartao.getStyleClass().add("cartao");
        cartao.setMaxSize(360, VBox.USE_PREF_SIZE);

        StackPane raiz = new StackPane(cartao);
        raiz.getStyleClass().add("fundo");

        return criarCena(raiz, 480, 540);
    }

    private Scene criarTelaRedefinicao(Stage stage) {
        Label titulo = new Label("Redefinir senha");
        titulo.getStyleClass().add("titulo");
        titulo.setMaxWidth(Double.MAX_VALUE);

        Label subtitulo = new Label("Informe seu e-mail para receber um código de redefinição");
        subtitulo.getStyleClass().add("subtitulo");
        subtitulo.setMaxWidth(Double.MAX_VALUE);
        subtitulo.setWrapText(true);

        TextField conta = new TextField();
        conta.setPromptText("Digite seu e-mail");
        TextField codigo = new TextField();
        codigo.setPromptText("Código enviado por e-mail");
        codigo.setDisable(true);
        PasswordField novaSenha = new PasswordField();
        novaSenha.setPromptText("Digite a nova senha");
        novaSenha.setDisable(true);
        PasswordField confirmarSenha = new PasswordField();
        confirmarSenha.setPromptText("Confirme a nova senha");
        confirmarSenha.setDisable(true);

        Label mensagemRedefinicao = new Label();
        mensagemRedefinicao.setMaxWidth(Double.MAX_VALUE);
        mensagemRedefinicao.setWrapText(true);

        Button botaoRedefinir = new Button("Redefinir senha");
        botaoRedefinir.setMaxWidth(Double.MAX_VALUE);
        botaoRedefinir.setDisable(true);

        Button botaoEnviarCodigo = new Button("Enviar código");
        botaoEnviarCodigo.setMaxWidth(Double.MAX_VALUE);
        botaoEnviarCodigo.setOnAction(e -> {
            String email = conta.getText().trim();
            if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                exibirMensagem(mensagemRedefinicao, "Informe um e-mail válido.", "erro");
                conta.requestFocus();
                return;
            }

            boolean emailEstavaBloqueado = conta.isDisable();
            boolean redefinicaoEstavaDisponivel = !botaoRedefinir.isDisable();
            conta.setDisable(true);
            botaoRedefinir.setDisable(true);
            executarOperacao(botaoEnviarCodigo, mensagemRedefinicao,
                    "Enviando solicitação...",
                    () -> {
                        codigo.setDisable(false);
                        novaSenha.setDisable(false);
                        confirmarSenha.setDisable(false);
                        botaoRedefinir.setDisable(false);
                        exibirMensagem(mensagemRedefinicao,
                                "Se a conta estiver cadastrada, enviaremos um código para o e-mail associado.",
                                "aviso");
                    },
                    erro -> {
                        conta.setDisable(emailEstavaBloqueado);
                        botaoRedefinir.setDisable(!redefinicaoEstavaDisponivel);
                        exibirErroApi(mensagemRedefinicao, erro);
                    },
                    () -> PasswordResetApi.fromEnvironment().solicitarCodigo(email));
        });

        botaoRedefinir.setOnAction(e -> {
            String valorCodigo = codigo.getText().trim();
            String senha = novaSenha.getText();
            if (valorCodigo.isBlank()) {
                exibirMensagem(mensagemRedefinicao, "Informe o código recebido por e-mail.", "erro");
                codigo.requestFocus();
                return;
            }
            if (senha.isEmpty()) {
                exibirMensagem(mensagemRedefinicao, "Informe a nova senha.", "erro");
                novaSenha.requestFocus();
                return;
            }
            if (confirmarSenha.getText().isEmpty()) {
                exibirMensagem(mensagemRedefinicao, "Confirme a nova senha.", "erro");
                confirmarSenha.requestFocus();
                return;
            }
            if (!senha.equals(confirmarSenha.getText())) {
                exibirMensagem(mensagemRedefinicao, "As senhas não coincidem.", "erro");
                confirmarSenha.requestFocus();
                return;
            }

            codigo.setDisable(true);
            novaSenha.setDisable(true);
            confirmarSenha.setDisable(true);
            botaoEnviarCodigo.setDisable(true);
            executarOperacao(botaoRedefinir, mensagemRedefinicao,
                    "Redefinindo senha...",
                    () -> {
                        codigo.clear();
                        novaSenha.clear();
                        confirmarSenha.clear();
                        botaoRedefinir.setDisable(true);
                        botaoEnviarCodigo.setDisable(true);
                        exibirMensagem(mensagemRedefinicao,
                                "Senha redefinida. Volte ao login para continuar.", "aviso");
                    },
                    erro -> {
                        codigo.setDisable(false);
                        novaSenha.setDisable(false);
                        confirmarSenha.setDisable(false);
                        botaoEnviarCodigo.setDisable(false);
                        exibirErroApi(mensagemRedefinicao, erro);
                    },
                    () -> PasswordResetApi.fromEnvironment()
                            .confirmarRedefinicao(conta.getText().trim(), valorCodigo, senha));
        });

        Hyperlink voltar = new Hyperlink("Voltar para o login");
        voltar.setOnAction(e -> stage.setScene(telaLogin));

        VBox cartao = new VBox(8,
                titulo, subtitulo,
                new Label("E-mail"), conta,
                botaoEnviarCodigo,
                new Label("Código de verificação"), codigo,
                new Label("Nova senha"), novaSenha,
                new Label("Confirmar nova senha"), confirmarSenha,
                mensagemRedefinicao, botaoRedefinir, voltar);
        cartao.getStyleClass().add("cartao");
        cartao.setMaxSize(360, VBox.USE_PREF_SIZE);

        StackPane raiz = new StackPane(cartao);
        raiz.getStyleClass().add("fundo");
        return criarCena(raiz, 480, 600);
    }

    private void executarOperacao(Button botao, Label mensagem, String textoProcessando,
                                  Runnable aoConcluir, Consumer<Throwable> aoFalhar,
                                  AcaoApi acao) {
        botao.setDisable(true);
        exibirMensagem(mensagem, textoProcessando, "aviso");

        Task<Void> tarefa = new Task<>() {
            @Override
            protected Void call() throws Exception {
                acao.executar();
                return null;
            }
        };
        tarefa.setOnSucceeded(e -> {
            botao.setDisable(false);
            aoConcluir.run();
        });
        tarefa.setOnFailed(e -> {
            botao.setDisable(false);
            aoFalhar.accept(tarefa.getException());
        });

        Thread thread = new Thread(tarefa, "password-reset-api");
        thread.setDaemon(true);
        thread.start();
    }

    private void exibirErroApi(Label mensagem, Throwable erro) {
        if (erro instanceof PasswordResetApi.ApiException apiErro) {
            exibirMensagem(mensagem,
                    "A API recusou a solicitação (HTTP " + apiErro.getStatusCode() + ").", "erro");
        } else if (erro instanceof IllegalStateException || erro instanceof IllegalArgumentException) {
            exibirMensagem(mensagem, erro.getMessage(), "erro");
        } else {
            exibirMensagem(mensagem,
                    "Não foi possível conectar à API. Verifique a conexão e LOGIN_API_BASE_URL.", "erro");
        }
    }

    private void exibirMensagem(Label label, String texto, String estilo) {
        label.setText(texto);
        label.getStyleClass().removeAll("erro", "aviso");
        label.getStyleClass().add(estilo);
    }

    @FunctionalInterface
    private interface AcaoApi {
        void executar() throws Exception;
    }

    private Scene criarCena(StackPane raiz, double largura, double altura) {
        Scene scene = new Scene(raiz, largura, altura);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        return scene;
    }

    private void entrar() {
        mensagem.setText("");

        if (campoUsuario.getText().isBlank()) {
            mensagem.setText("Informe o usuário.");
            campoUsuario.requestFocus();
            return;
        }
        if (campoSenha.getText().isEmpty()) {
            mensagem.setText("Informe a senha.");
            campoSenha.requestFocus();
            return;
        }

        // Ponto de integração: valide aqui no banco de dados, AD/LDAP ou API.
        mensagem.setText("Autenticação ainda não configurada.");
        campoSenha.clear();
    }

    private void informar(Stage dono, String titulo, String texto) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, texto);
        alerta.initOwner(dono);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
