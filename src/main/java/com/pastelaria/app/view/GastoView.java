package com.pastelaria.app.view;

import com.pastelaria.app.controller.GastoController;
import com.pastelaria.app.model.Gasto;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Tela de Registro de Gastos: despesas do dia a dia (compra de insumos,
 * embalagens, gastos fixos), usada para cruzar com o faturamento no Dashboard.
 */
public class GastoView {

    private final GastoController controller = new GastoController();
    private final BorderPane view = new BorderPane();
    private final TableView<Gasto> tabela = new TableView<>();

    private final TextField campoDescricao = new TextField();
    private final TextField campoValor = new TextField();
    private final DatePicker campoData = new DatePicker(LocalDate.now());
    private final ComboBox<String> campoCategoria = new ComboBox<>();

    public GastoView() {
        construirTela();
        controller.carregarPorPeriodo(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public BorderPane getView() {
        return view;
    }

    private void construirTela() {
        TableColumn<Gasto, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colData.setPrefWidth(100);

        TableColumn<Gasto, String> colDescricao = new TableColumn<>("Descrição");
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colDescricao.setPrefWidth(220);

        TableColumn<Gasto, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(120);

        TableColumn<Gasto, Double> colValor = new TableColumn<>("Valor (R$)");
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));
        colValor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : String.format(new Locale("pt", "BR"), "R$ %.2f", valor));
            }
        });
        colValor.setPrefWidth(110);

        tabela.getColumns().addAll(colData, colDescricao, colCategoria, colValor);
        tabela.setItems(controller.getGastosObservaveis());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        campoCategoria.getItems().addAll("Insumo", "Embalagem", "Fixo", "Outro");
        campoCategoria.setValue("Insumo");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(15));
        form.addRow(0, new Label("Descrição:"), campoDescricao);
        form.addRow(1, new Label("Valor (R$):"), campoValor);
        form.addRow(2, new Label("Data:"), campoData);
        form.addRow(3, new Label("Categoria:"), campoCategoria);

        Button btnSalvar = new Button("Registrar Gasto");
        btnSalvar.setOnAction(e -> salvar());

        Button btnExcluir = new Button("Excluir Selecionado");
        btnExcluir.setOnAction(e -> excluir());

        Button btnFiltrarMes = new Button("Ver Mês Atual");
        btnFiltrarMes.setOnAction(e -> controller.carregarPorPeriodo(LocalDate.now().withDayOfMonth(1), LocalDate.now()));

        HBox botoes = new HBox(10, btnSalvar, btnExcluir);
        botoes.setAlignment(Pos.CENTER_LEFT);
        form.add(botoes, 0, 4, 2, 1);

        VBox painelDireito = new VBox(10, new Label("Registrar Despesa"), form);
        painelDireito.setPadding(new Insets(10));
        painelDireito.setPrefWidth(340);

        VBox painelEsquerdo = new VBox(10, new Label("Gastos Registrados"), btnFiltrarMes, tabela);
        painelEsquerdo.setPadding(new Insets(10));

        SplitPane split = new SplitPane(painelEsquerdo, painelDireito);
        split.setDividerPositions(0.6);
        view.setCenter(split);
    }

    private void salvar() {
        try {
            Gasto gasto = new Gasto();
            gasto.setDescricao(campoDescricao.getText());
            gasto.setValor(Double.parseDouble(campoValor.getText().replace(",", ".")));
            gasto.setData(campoData.getValue() != null ? campoData.getValue() : LocalDate.now());
            gasto.setCategoria(campoCategoria.getValue());

            controller.salvar(gasto);
            campoDescricao.clear();
            campoValor.clear();
        } catch (NumberFormatException e) {
            mostrarErro("Informe um valor numérico válido.");
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        Gasto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarErro("Selecione um gasto para excluir.");
            return;
        }
        controller.excluir(sel);
    }

    private void mostrarErro(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
