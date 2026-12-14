package br.com.calculadora;

import br.com.calculadora.Juros.Linha;
import br.com.calculadora.Juros.Unidade;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class App extends Application {

    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private final TextField capital = campo("Ex.: 1.000,00");
    private final TextField taxa = campo("Ex.: 2,5");
    private final TextField prazo = campo("Ex.: 12");
    private final ComboBox<Unidade> unidadeTaxa = unidades();
    private final ComboBox<Unidade> unidadePrazo = unidades();

    private final Label montanteSimples = new Label();
    private final Label jurosSimples = new Label();
    private final Label montanteComposto = new Label();
    private final Label jurosCompostos = new Label();
    private final Label mensagem = new Label();
    private final TableView<Linha> tabela = new TableView<>();

    @Override
    public void start(Stage stage) {
        // No campo de prazo as unidades aparecem no plural
        unidadePrazo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Unidade u) {
                return u == Unidade.ANO ? "anos" : "meses";
            }

            @Override
            public Unidade fromString(String texto) {
                return "anos".equals(texto) ? Unidade.ANO : Unidade.MES;
            }
        });

        Label titulo = new Label("Calculadora de Juros");
        titulo.getStyleClass().add("titulo");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Capital (R$)"), capital);
        form.addRow(1, new Label("Taxa (%) ao"), taxa, unidadeTaxa);
        form.addRow(2, new Label("Prazo"), prazo, unidadePrazo);
        GridPane.setHgrow(capital, Priority.ALWAYS);
        GridPane.setHgrow(taxa, Priority.ALWAYS);
        GridPane.setColumnSpan(capital, 2);

        Button calcular = new Button("Calcular");
        calcular.setDefaultButton(true); // Enter calcula
        calcular.setOnAction(e -> calcular());
        Button limpar = new Button("Limpar");
        limpar.getStyleClass().add("secundario");
        limpar.setOnAction(e -> limpar());

        HBox cartoes = new HBox(12,
                cartao("Juros Simples", montanteSimples, jurosSimples),
                cartao("Juros Compostos", montanteComposto, jurosCompostos));

        tabela.getColumns().add(coluna("Período", l -> String.valueOf(l.periodo())));
        tabela.getColumns().add(coluna("Montante simples", l -> moeda(l.montanteSimples())));
        tabela.getColumns().add(coluna("Montante composto", l -> moeda(l.montanteComposto())));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Preencha os campos e clique em Calcular."));
        VBox.setVgrow(tabela, Priority.ALWAYS);

        mensagem.getStyleClass().add("erro");
        mensagem.setWrapText(true);

        VBox raiz = new VBox(14, titulo, form, new HBox(10, calcular, limpar), mensagem, cartoes, tabela);
        raiz.setPadding(new Insets(20));
        limpar();

        Scene scene = new Scene(raiz, 560, 680);
        scene.getStylesheets().add(getClass().getResource("estilo.css").toExternalForm());
        stage.setTitle("Calculadora de Juros");
        stage.setMinWidth(520);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private void calcular() {
        try {
            BigDecimal c = Entrada.dinheiro(capital.getText());
            List<Linha> linhas = Juros.evolucao(c, Entrada.taxa(taxa.getText()), unidadeTaxa.getValue(),
                    Entrada.prazo(prazo.getText()), unidadePrazo.getValue());
            Linha fim = linhas.get(linhas.size() - 1);

            montanteSimples.setText(moeda(fim.montanteSimples()));
            jurosSimples.setText("Juros: " + moeda(fim.montanteSimples().subtract(c)));
            montanteComposto.setText(moeda(fim.montanteComposto()));
            jurosCompostos.setText("Juros: " + moeda(fim.montanteComposto().subtract(c)));
            tabela.setItems(FXCollections.observableArrayList(linhas));
            mensagem.setText("");
        } catch (IllegalArgumentException e) {
            zerarResultados();
            mensagem.setText(e.getMessage());
        }
    }

    private void limpar() {
        capital.clear();
        taxa.clear();
        prazo.clear();
        unidadeTaxa.setValue(Unidade.MES);
        unidadePrazo.setValue(Unidade.MES);
        mensagem.setText("");
        zerarResultados();
    }

    private void zerarResultados() {
        montanteSimples.setText("—");
        montanteComposto.setText("—");
        jurosSimples.setText("Juros: —");
        jurosCompostos.setText("Juros: —");
        tabela.getItems().clear();
    }

    private static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor);
    }

    private static TextField campo(String dica) {
        TextField t = new TextField();
        t.setPromptText(dica);
        return t;
    }

    private static ComboBox<Unidade> unidades() {
        ComboBox<Unidade> c = new ComboBox<>(FXCollections.observableArrayList(Unidade.values()));
        c.setMinWidth(100);
        return c;
    }

    private static VBox cartao(String nome, Label montante, Label juros) {
        Label titulo = new Label(nome);
        montante.getStyleClass().add("montante");
        VBox caixa = new VBox(6, titulo, montante, juros);
        caixa.getStyleClass().add("cartao");
        caixa.setPrefWidth(0);
        HBox.setHgrow(caixa, Priority.ALWAYS);
        return caixa;
    }

    private static TableColumn<Linha, String> coluna(String nome, Function<Linha, String> valor) {
        TableColumn<Linha, String> c = new TableColumn<>(nome);
        c.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        c.setSortable(false);
        return c;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
