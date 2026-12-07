package br.com.escola.matricula;

import br.com.escola.matricula.db.Conexao;
import br.com.escola.matricula.model.Aluno;
import br.com.escola.matricula.repository.AlunoRepository;
import br.com.escola.matricula.repository.CpfDuplicadoException;
import br.com.escola.matricula.util.CepValidator;
import br.com.escola.matricula.util.CpfValidator;
import br.com.escola.matricula.util.DataNascimentoValidator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.regex.Pattern;

public class MatriculaApplication extends Application {

    private static final Pattern NOME = Pattern.compile("^\\p{L}[\\p{L} .'-]{2,149}$");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final AlunoRepository repository = new AlunoRepository();
    private final TableView<Aluno> tabela = new TableView<>();
    private final TextField matriculaField = new TextField();
    private final TextField nomeField = new TextField();
    private final TextField cpfField = new TextField();
    private final DatePicker nascimentoPicker = new DatePicker();
    private final Label idadeLabel = new Label("A idade será calculada automaticamente.");
    private final TextField emailField = new TextField();
    private final TextField enderecoField = new TextField();
    private final TextField cepField = new TextField();
    private final TextField buscaField = new TextField();
    private final Label statusLabel = new Label("Pronto");
    private final Label totalLabel = new Label();
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Sistema de Matrícula de Alunos");

        try {
            repository.inicializarEsquema();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Falha na conexão",
                    "Não foi possível conectar ao banco de dados (" + Conexao.getUrl() + ").\n"
                            + "Verifique se o PostgreSQL está ativo e as variáveis DB_URL, DB_USER e DB_PASSWORD.\n\n"
                            + e.getMessage());
            Platform.exit();
            return;
        }

        configurarTabela();
        BorderPane root = criarLayout();
        Scene scene = new Scene(root, 1120, 720);
        stage.setMinWidth(640);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
        atualizarTabela();
    }

    private BorderPane criarLayout() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f3f6fb;");
        root.setTop(criarCabecalho());
        root.setCenter(criarConteudo());
        root.setBottom(statusLabel);
        statusLabel.setStyle("-fx-text-fill: #64748b; -fx-padding: 12 0 0 2;");
        return root;
    }

    private VBox criarCabecalho() {
        Label titulo = new Label("Matrícula de Alunos");
        titulo.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #172554;");
        Label subtitulo = new Label("Gerencie os cadastros da sua instituição");
        subtitulo.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        VBox textos = new VBox(4, titulo, subtitulo);
        textos.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);
        titulo.setAlignment(Pos.CENTER);
        subtitulo.setMaxWidth(Double.MAX_VALUE);
        subtitulo.setAlignment(Pos.CENTER);
        totalLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        StackPane linhaTitulo = new StackPane(textos, totalLabel);
        StackPane.setAlignment(totalLabel, Pos.CENTER_RIGHT);
        linhaTitulo.setPadding(new Insets(0, 0, 18, 0));

        buscaField.setPromptText("Buscar por matrícula ou CPF");
        buscaField.setPrefWidth(340);
        Button buscarButton = botao("Buscar", "#2563eb");
        buscarButton.setOnAction(event -> buscarAluno());
        Button limparBuscaButton = botao("Mostrar todos", "#e2e8f0");
        limparBuscaButton.setStyle(estiloBotaoClaro());
        limparBuscaButton.setOnAction(event -> {
            buscaField.clear();
            atualizarTabela();
        });

        HBox busca = new HBox(10, buscaField, buscarButton, limparBuscaButton);
        buscaField.setMinWidth(0);
        HBox.setHgrow(buscaField, Priority.ALWAYS);
        busca.setAlignment(Pos.CENTER_LEFT);
        busca.setPadding(new Insets(14));
        busca.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        VBox cabecalho = new VBox(linhaTitulo, busca);
        cabecalho.setPadding(new Insets(0, 0, 18, 0));
        return cabecalho;
    }

    private ScrollPane criarConteudo() {
        VBox formulario = criarFormulario();
        VBox lista = criarLista();

        SplitPane conteudo = new SplitPane(formulario, lista);
        conteudo.setMinSize(0, 0);
        conteudo.setDividerPositions(0.35);

        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.setPannable(true);
        rolagem.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        rolagem.viewportBoundsProperty().addListener((observable, anterior, limites) -> {
            boolean estreito = limites.getWidth() < 900;
            conteudo.setOrientation(estreito ? Orientation.VERTICAL : Orientation.HORIZONTAL);
            conteudo.setDividerPositions(estreito ? 0.58 : 0.35);
        });
        return rolagem;
    }

    private VBox criarFormulario() {
        Label titulo = new Label("Dados do aluno");
        titulo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #172554;");

        matriculaField.setEditable(false);
        matriculaField.setPromptText("Gerada automaticamente ao salvar");
        nomeField.setPromptText("Nome completo");
        cpfField.setPromptText("000.000.000-00");
        cpfField.setTextFormatter(new TextFormatter<String>(change ->
                CpfValidator.somenteDigitos(change.getControlNewText()).length() <= 11 ? change : null));
        nascimentoPicker.setPromptText("dd/mm/aaaa");
        configurarCampoDataNascimento();
        nascimentoPicker.valueProperty().addListener((observable, anterior, nascimento) -> atualizarIdade());
        idadeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        emailField.setPromptText("aluno@exemplo.com");
        enderecoField.setPromptText("Rua, número, bairro, cidade/UF");
        cepField.setPromptText("00000-000");
        cepField.setTextFormatter(new TextFormatter<String>(change ->
                CepValidator.somenteDigitos(change.getControlNewText()).length() <= 8 ? change : null));

        VBox formulario = new VBox(13,
                titulo,
                campo("Matrícula", matriculaField),
                campo("Nome completo", nomeField),
                campo("CPF", cpfField),
                campo("Data de nascimento", nascimentoPicker),
                idadeLabel,
                campo("E-mail", emailField),
                campo("Endereço", enderecoField),
                campo("CEP", cepField));

        Button novoButton = botao("Novo", "#e2e8f0");
        novoButton.setStyle(estiloBotaoClaro());
        novoButton.setOnAction(event -> limparFormulario());
        Button salvarButton = botao("Salvar", "#2563eb");
        salvarButton.setOnAction(event -> salvarAluno());
        Button excluirButton = botao("Excluir", "#dc2626");
        excluirButton.setOnAction(event -> excluirAluno());

        HBox acoes = new HBox(8, novoButton, salvarButton, excluirButton);
        acoes.setAlignment(Pos.CENTER_LEFT);

        VBox cartao = new VBox(18, formulario, acoes);
        cartao.setPadding(new Insets(20));
        cartao.setPrefWidth(350);
        cartao.setMinWidth(0);
        cartao.setMaxWidth(Double.MAX_VALUE);
        cartao.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        return cartao;
    }

    private VBox criarLista() {
        Label titulo = new Label("Alunos cadastrados");
        titulo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #172554;");

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label("Nenhum aluno cadastrado."));
        tabela.getSelectionModel().selectedItemProperty().addListener((observable, anterior, aluno) -> {
            if (aluno != null) {
                preencherFormulario(aluno);
            }
        });

        VBox lista = new VBox(14, titulo, tabela);
        lista.setPadding(new Insets(20));
        lista.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        VBox.setVgrow(tabela, Priority.ALWAYS);
        return lista;
    }

    private void configurarTabela() {
        TableColumn<Aluno, String> matricula = new TableColumn<>("Matrícula");
        matricula.setCellValueFactory(celula ->
                new ReadOnlyStringWrapper(celula.getValue().getMatricula()));
        matricula.setPrefWidth(110);

        TableColumn<Aluno, String> nome = new TableColumn<>("Nome");
        nome.setCellValueFactory(celula ->
                new ReadOnlyStringWrapper(celula.getValue().getNome()));
        nome.setPrefWidth(220);

        TableColumn<Aluno, String> cpf = new TableColumn<>("CPF");
        cpf.setCellValueFactory(celula ->
                new ReadOnlyStringWrapper(CpfValidator.formatar(celula.getValue().getCpf())));
        cpf.setPrefWidth(140);

        TableColumn<Aluno, String> idade = new TableColumn<>("Idade");
        idade.setCellValueFactory(celula ->
                new ReadOnlyStringWrapper(celula.getValue().getIdade() + " anos"));
        idade.setPrefWidth(90);

        tabela.getColumns().setAll(List.of(matricula, nome, cpf, idade));
    }

    private VBox campo(String rotulo, javafx.scene.control.Control controle) {
        Label label = new Label(rotulo);
        label.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        controle.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, label, controle);
    }

    private void configurarCampoDataNascimento() {
        nascimentoPicker.setEditable(true);
        nascimentoPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate data) {
                return data == null ? "" : FORMATO_DATA.format(data);
            }

            @Override
            public LocalDate fromString(String texto) {
                return texto == null || texto.isBlank() ? null : LocalDate.parse(texto, FORMATO_DATA);
            }
        });

        nascimentoPicker.getEditor().setTextFormatter(new TextFormatter<>(change -> {
            String textoAtual = change.getControlText();
            int inicioRemocao = change.getRangeStart();
            int fimRemocao = change.getRangeEnd();
            if (change.isDeleted() && fimRemocao - inicioRemocao == 1
                    && textoAtual.charAt(inicioRemocao) == '/') {
                if (change.getControlCaretPosition() == fimRemocao && inicioRemocao > 0) {
                    change.setRange(inicioRemocao - 1, fimRemocao);
                } else if (change.getControlCaretPosition() == inicioRemocao
                        && fimRemocao < textoAtual.length()) {
                    change.setRange(inicioRemocao, fimRemocao + 1);
                }
            }

            String texto = change.getControlNewText();
            if (!texto.matches("[0-9/]*")) {
                return null;
            }

            String digitos = texto.replace("/", "");
            if (digitos.length() > 8) {
                return null;
            }

            int posicaoOriginal = Math.min(change.getRangeStart() + change.getText().length(), texto.length());
            int digitosAntesDoCursor = texto.substring(0, posicaoOriginal).replace("/", "").length();
            String formatado = formatarDataParcial(digitos);
            int cursor = calcularPosicaoCursor(digitosAntesDoCursor);

            change.setRange(0, change.getControlText().length());
            change.setText(formatado);
            change.setCaretPosition(cursor);
            change.setAnchor(cursor);
            return change;
        }));
    }

    private String formatarDataParcial(String digitos) {
        if (digitos.length() >= 4) {
            return digitos.substring(0, 2) + "/" + digitos.substring(2, 4) + "/"
                    + digitos.substring(4);
        }
        if (digitos.length() == 2) {
            return digitos + "/";
        }
        if (digitos.length() > 2) {
            return digitos.substring(0, 2) + "/" + digitos.substring(2);
        }
        return digitos;
    }

    private int calcularPosicaoCursor(int quantidadeDigitos) {
        if (quantidadeDigitos <= 2) {
            return quantidadeDigitos == 2 ? 3 : quantidadeDigitos;
        }
        if (quantidadeDigitos <= 4) {
            return quantidadeDigitos == 4 ? 6 : quantidadeDigitos + 1;
        }
        return quantidadeDigitos + 2;
    }

    private Button botao(String texto, String cor) {
        Button button = new Button(texto);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: " + cor + "; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 14;");
        return button;
    }

    private String estiloBotaoClaro() {
        return "-fx-background-color: #e2e8f0; -fx-text-fill: #334155; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 9 14;";
    }

    private void salvarAluno() {
        try {
            Aluno aluno = lerFormulario();
            if (matriculaField.getText().isBlank()) {
                aluno = repository.inserir(aluno);
                statusLabel.setText("Aluno matriculado com sucesso. Matrícula: " + aluno.getMatricula());
            } else {
                aluno.setMatricula(matriculaField.getText());
                if (!repository.atualizar(aluno)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Aluno não encontrado",
                            "O aluno não existe mais no banco de dados.");
                    atualizarTabela();
                    return;
                }
                statusLabel.setText("Dados do aluno atualizados com sucesso.");
            }
            atualizarTabela();
            preencherFormulario(aluno);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Verifique os dados", e.getMessage());
        } catch (CpfDuplicadoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "CPF já cadastrado", e.getMessage());
        } catch (SQLException e) {
            mostrarErroBanco(e);
        }
    }

    private Aluno lerFormulario() {
        String nome = nomeField.getText().trim();
        if (!NOME.matcher(nome).matches()) {
            throw new IllegalArgumentException(
                    "Informe um nome válido com 3 a 150 caracteres (letras, espaços, ponto, apóstrofo ou hífen).");
        }

        String cpf = CpfValidator.somenteDigitos(cpfField.getText());
        if (!CpfValidator.isValido(cpf)) {
            throw new IllegalArgumentException("Informe um CPF válido.");
        }

        LocalDate nascimento;
        try {
            nascimento = nascimentoPicker.getEditor().getText().isBlank()
                    ? null
                    : LocalDate.parse(nascimentoPicker.getEditor().getText(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/mm/aaaa.");
        }
        DataNascimentoValidator.validar(nascimento);
        nascimentoPicker.setValue(nascimento);

        String email = emailField.getText().trim();
        if (email.length() > 150 || !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }

        String endereco = enderecoField.getText().trim();
        if (endereco.length() < 5 || endereco.length() > 255) {
            throw new IllegalArgumentException("O endereço deve ter de 5 a 255 caracteres.");
        }

        String cepDigitado = cepField.getText().trim();
        if (!CepValidator.isValido(cepDigitado)) {
            throw new IllegalArgumentException("Informe um CEP válido com 8 dígitos.");
        }
        String cep = CepValidator.somenteDigitos(cepDigitado);

        return new Aluno(nome, cpf, nascimento, email, endereco, cep);
    }

    private void buscarAluno() {
        String identificador = buscaField.getText().trim();
        if (identificador.isEmpty()) {
            atualizarTabela();
            return;
        }

        String digitos = CpfValidator.somenteDigitos(identificador);
        try {
            Aluno encontrado;
            if (digitos.length() == 11) {
                if (!CpfValidator.isValido(digitos)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "CPF inválido", "Informe um CPF válido para a busca.");
                    return;
                }
                encontrado = repository.buscarPorCpf(digitos).orElse(null);
            } else {
                encontrado = repository.buscarPorMatricula(digitos).orElse(null);
            }

            if (encontrado == null) {
                tabela.setItems(FXCollections.observableArrayList());
                totalLabel.setText("0 alunos");
                statusLabel.setText("Nenhum aluno encontrado.");
                limparFormulario();
                return;
            }

            tabela.setItems(FXCollections.observableArrayList(encontrado));
            tabela.getSelectionModel().select(encontrado);
            statusLabel.setText("Aluno encontrado.");
        } catch (SQLException e) {
            mostrarErroBanco(e);
        }
    }

    private void excluirAluno() {
        String matricula = matriculaField.getText();
        if (matricula.isBlank()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecione um aluno",
                    "Selecione um aluno na lista antes de excluir.");
            return;
        }

        Aluno aluno = tabela.getSelectionModel().getSelectedItem();
        String nome = aluno == null ? nomeField.getText() : aluno.getNome();
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.initOwner(stage);
        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir " + nome + "?");
        confirmacao.setContentText("Esta ação é definitiva.");

        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (repository.excluirPorMatricula(matricula)) {
                limparFormulario();
                atualizarTabela();
                statusLabel.setText("Aluno excluído com sucesso.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Aluno não encontrado",
                        "O aluno não existe mais no banco de dados.");
                atualizarTabela();
            }
        } catch (SQLException e) {
            mostrarErroBanco(e);
        }
    }

    private void atualizarTabela() {
        try {
            var alunos = repository.listarTodos();
            tabela.setItems(FXCollections.observableArrayList(alunos));
            totalLabel.setText(alunos.size() + (alunos.size() == 1 ? " aluno" : " alunos"));
        } catch (SQLException e) {
            mostrarErroBanco(e);
        }
    }

    private void preencherFormulario(Aluno aluno) {
        matriculaField.setText(aluno.getMatricula());
        nomeField.setText(aluno.getNome());
        cpfField.setText(CpfValidator.formatar(aluno.getCpf()));
        nascimentoPicker.setValue(aluno.getDataNascimento());
        emailField.setText(aluno.getEmail());
        enderecoField.setText(aluno.getEndereco());
        cepField.setText(CepValidator.formatar(aluno.getCep()));
    }

    private void atualizarIdade() {
        try {
            int idade = DataNascimentoValidator.calcularIdade(nascimentoPicker.getValue());
            idadeLabel.setText("Idade atual: " + idade + (idade == 1 ? " ano" : " anos"));
            idadeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
        } catch (IllegalArgumentException e) {
            idadeLabel.setText(nascimentoPicker.getValue() == null
                    ? "A idade será calculada automaticamente."
                    : e.getMessage());
            idadeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        }
    }

    private void limparFormulario() {
        tabela.getSelectionModel().clearSelection();
        matriculaField.clear();
        nomeField.clear();
        cpfField.clear();
        nascimentoPicker.setValue(null);
        emailField.clear();
        enderecoField.clear();
        cepField.clear();
    }

    private void mostrarErroBanco(SQLException e) {
        statusLabel.setText("Ocorreu um erro ao acessar o banco de dados.");
        mostrarAlerta(Alert.AlertType.ERROR, "Erro de banco de dados", e.getMessage());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.initOwner(stage);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
