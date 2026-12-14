package br.com.calculadora;

import java.text.NumberFormat;
import java.util.Locale;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Main extends Application {

    private TextField txtCapital;
    private TextField txtTaxa;
    private TextField txtTempo;

    private ComboBox<String> cbTipo;

    private Label lblJuros;
    private Label lblMontante;
    private Label lblErro;

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(
                    new Locale("pt", "BR"));

    @Override
    public void start(Stage stage) {

        Label titulo = new Label(
                "CALCULADORA DE JUROS");

        titulo.setFont(Font.font("Arial", 24));

        Label subtitulo = new Label(
                "Juros Simples e Juros Compostos");

        txtCapital = new TextField();
        txtCapital.setPromptText("Ex.: 1000,00");

        txtTaxa = new TextField();
        txtTaxa.setPromptText("Ex.: 2");

        txtTempo = new TextField();
        txtTempo.setPromptText("Ex.: 12");

        cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll(
                "Juros Simples",
                "Juros Compostos"
        );
        cbTipo.setValue("Juros Simples");

        Button btnCalcular = new Button("Calcular");
        Button btnLimpar = new Button("Limpar");

        btnCalcular.setMaxWidth(Double.MAX_VALUE);
        btnLimpar.setMaxWidth(Double.MAX_VALUE);

        lblJuros = new Label("Juros: R$ 0,00");
        lblMontante = new Label("Montante: R$ 0,00");
        lblErro = new Label();

        lblJuros.setFont(Font.font("Arial", 16));
        lblMontante.setFont(Font.font("Arial", 18));

        GridPane formulario = new GridPane();

        formulario.setHgap(12);
        formulario.setVgap(15);

        formulario.add(new Label("Capital inicial (R$):"),
                0, 0);
        formulario.add(txtCapital, 1, 0);

        formulario.add(new Label("Taxa de juros (%):"),
                0, 1);
        formulario.add(txtTaxa, 1, 1);

        formulario.add(new Label("Tempo (períodos):"),
                0, 2);
        formulario.add(txtTempo, 1, 2);

        formulario.add(new Label("Tipo de juros:"),
                0, 3);
        formulario.add(cbTipo, 1, 3);

        ColumnConstraints coluna1 =
                new ColumnConstraints();

        ColumnConstraints coluna2 =
                new ColumnConstraints();

        coluna2.setHgrow(Priority.ALWAYS);

        formulario.getColumnConstraints().addAll(
                coluna1, coluna2
        );

        txtCapital.setMaxWidth(Double.MAX_VALUE);
        txtTaxa.setMaxWidth(Double.MAX_VALUE);
        txtTempo.setMaxWidth(Double.MAX_VALUE);
        cbTipo.setMaxWidth(Double.MAX_VALUE);

        HBox botoes = new HBox(12,
                btnCalcular, btnLimpar);

        botoes.setAlignment(Pos.CENTER);
        HBox.setHgrow(btnCalcular, Priority.ALWAYS);
        HBox.setHgrow(btnLimpar, Priority.ALWAYS);

        VBox resultados = new VBox(15,
                new Label("RESULTADO DO CÁLCULO"),
                lblJuros,
                lblMontante
        );

        resultados.setPadding(new Insets(15));
        resultados.setStyle(
                "-fx-background-color: #e8f4fd;" +
                "-fx-background-radius: 8;"
        );

        VBox layout = new VBox(18,
                titulo,
                subtitulo,
                new Separator(),
                formulario,
                botoes,
                lblErro,
                resultados
        );

        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.CENTER);

        btnCalcular.setOnAction(e -> calcular());
        btnLimpar.setOnAction(e -> limpar());

        Scene scene = new Scene(layout, 480, 530);

        stage.setTitle("Calculadora de Juros - JavaFX");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private double converterNumero(String valor) {

        return Double.parseDouble(
                valor.trim().replace(",", ".")
        );
    }

    private void calcular() {

        try {

            double capital =
                    converterNumero(txtCapital.getText());

            double taxa =
                    converterNumero(txtTaxa.getText());

            double tempo =
                    converterNumero(txtTempo.getText());

            if (!Double.isFinite(capital)
                    || !Double.isFinite(taxa)
                    || !Double.isFinite(tempo)) {

                throw new IllegalArgumentException(
                        "Informe valores numéricos válidos.");
            }

            if (capital <= 0 || taxa < 0 || tempo <= 0) {

                throw new IllegalArgumentException(
                        "Capital e tempo devem ser positivos. " +
                        "A taxa não pode ser negativa.");
            }

            double juros;
            double montante;

            double taxaDecimal = taxa / 100.0;

            if (cbTipo.getValue().equals("Juros Simples")) {

                juros = capital * taxaDecimal * tempo;

                montante = capital + juros;

            } else {

                montante = capital *
                        Math.pow(1 + taxaDecimal, tempo);

                juros = montante - capital;
            }

            lblJuros.setText(
                    "Juros: " + moeda.format(juros));

            lblMontante.setText(
                    "Montante: " + moeda.format(montante));

            lblErro.setText("");

        } catch (NumberFormatException ex) {

            lblErro.setText(
                    "Preencha todos os campos com números válidos.");

        } catch (IllegalArgumentException ex) {

            lblErro.setText(ex.getMessage());
        }
    }

    private void limpar() {

        txtCapital.clear();
        txtTaxa.clear();
        txtTempo.clear();

        cbTipo.setValue("Juros Simples");

        lblJuros.setText("Juros: R$ 0,00");
        lblMontante.setText("Montante: R$ 0,00");

        lblErro.setText("");
    }

    public static void main(String[] args) {
        launch(args);
    }
}