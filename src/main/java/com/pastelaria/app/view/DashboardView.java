package com.pastelaria.app.view;

import com.pastelaria.app.controller.DashboardController;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Dashboard com o resumo Diário e o resumo dos últimos 7 dias (Semanal),
 * cruzando faturamento, custo dos produtos vendidos, gastos e lucro/fluxo de caixa.
 */
public class DashboardView {

    private final DashboardController controller = new DashboardController();
    private final BorderPane view = new BorderPane();

    private final Locale ptBr = new Locale("pt", "BR");

    // Labels do resumo diário
    private final Label diaFaturado = new Label();
    private final Label diaCusto = new Label();
    private final Label diaLucroBruto = new Label();
    private final Label diaGastos = new Label();
    private final Label diaFluxoCaixa = new Label();
    private final Label diaMesas = new Label();

    // Labels do resumo semanal
    private final Label semFaturado = new Label();
    private final Label semCusto = new Label();
    private final Label semLucroBruto = new Label();
    private final Label semGastos = new Label();
    private final Label semFluxoCaixa = new Label();
    private final Label semMesas = new Label();

    public DashboardView() {
        construirTela();
        atualizar();
    }

    public BorderPane getView() {
        return view;
    }

    public void atualizar() {
        DashboardController.ResumoPeriodo dia = controller.gerarResumoDiario(LocalDate.now());
        preencher(dia, diaFaturado, diaCusto, diaLucroBruto, diaGastos, diaFluxoCaixa, diaMesas);

        DashboardController.ResumoPeriodo semana = controller.gerarResumoSemanal();
        preencher(semana, semFaturado, semCusto, semLucroBruto, semGastos, semFluxoCaixa, semMesas);
    }

    private void preencher(DashboardController.ResumoPeriodo r, Label faturado, Label custo,
                            Label lucroBruto, Label gastos, Label fluxoCaixa, Label mesas) {
        faturado.setText(String.format(ptBr, "Total Faturado: R$ %.2f", r.totalFaturado));
        custo.setText(String.format(ptBr, "Custo dos Produtos Vendidos (CPV): R$ %.2f", r.totalCustoVendas));
        lucroBruto.setText(String.format(ptBr, "Lucro Bruto (Faturado - CPV): R$ %.2f", r.lucroBruto));
        gastos.setText(String.format(ptBr, "Gastos/Despesas Registrados: R$ %.2f", r.totalGastos));
        fluxoCaixa.setText(String.format(ptBr, "Fluxo de Caixa (Faturado - Gastos): R$ %.2f", r.fluxoCaixa));
        mesas.setText("Mesas Fechadas: " + r.quantidadeMesas);

        lucroBruto.setStyle(r.lucroBruto >= 0 ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;" : "-fx-text-fill: #c62828; -fx-font-weight: bold;");
        fluxoCaixa.setStyle(r.fluxoCaixa >= 0 ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;" : "-fx-text-fill: #c62828; -fx-font-weight: bold;");
    }

    private void construirTela() {
        VBox painelDiario = criarPainel("📅 Resumo Diário (Hoje)",
                diaFaturado, diaCusto, diaLucroBruto, diaGastos, diaFluxoCaixa, diaMesas);

        VBox painelSemanal = criarPainel("🗓️ Resumo Semanal (Últimos 7 dias)",
                semFaturado, semCusto, semLucroBruto, semGastos, semFluxoCaixa, semMesas);

        Button btnAtualizar = new Button("🔄 Atualizar Dashboard");
        btnAtualizar.setOnAction(e -> atualizar());

        HBox painelSuperior = new HBox(20, painelDiario, painelSemanal);
        painelSuperior.setPadding(new Insets(15));

        VBox root = new VBox(15, btnAtualizar, painelSuperior);
        root.setPadding(new Insets(15));

        view.setCenter(root);
    }

    private VBox criarPainel(String titulo, Label... labels) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox box = new VBox(8);
        box.getChildren().add(lblTitulo);
        box.getChildren().add(new Separator());
        for (Label l : labels) {
            l.setFont(Font.font("System", 13));
            box.getChildren().add(l);
        }
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #f7f7f7; -fx-background-radius: 8; -fx-border-color: #ddd; -fx-border-radius: 8;");
        box.setPrefWidth(420);
        return box;
    }
}
