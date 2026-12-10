package br.com.login;

import javafx.application.Application;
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

public class LoginApp extends Application {

    private final TextField campoUsuario = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label mensagem = new Label();

    @Override
    public void start(Stage stage) {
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
        linkSenha.setOnAction(e -> informar(stage, "Recuperar senha",
                "A recuperação de senha ainda não foi implementada."));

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

        Scene scene = new Scene(raiz, 480, 540);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setTitle("Login");
        stage.setScene(scene);
        stage.setMinWidth(420);
        stage.setMinHeight(540);
        stage.show();
        campoUsuario.requestFocus();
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
