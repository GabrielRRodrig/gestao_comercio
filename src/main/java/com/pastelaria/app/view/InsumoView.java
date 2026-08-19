package com.pastelaria.app.view;

import com.pastelaria.app.controller.InsumoController;
import com.pastelaria.app.model.Insumo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Tela de Gestão de Insumos: cadastro de compras e cálculo automático do
 * custo da porção de uso.
 */
public class InsumoView {

    private final InsumoController controller = new InsumoController();
    private final BorderPane view = new BorderPane();

    private final TableView<Insumo> tabela = new TableView<>();

    // Campos do formulário
    private final TextField campoNome = new TextField();
    private final TextField campoPreco = new TextField();
    private final TextField campoQuantidade = new TextField();
    private final ComboBox<Insumo.UnidadeMedida> campoUnidade = new ComboBox<>();
    private final TextField campoRendimento = new TextField("100");
    private final TextField campoTamanhoPorcao = new TextField();
    private final Label labelCustoPorcaoPreview = new Label("Custo da porção: R$ 0,00");

    private Insumo insumoSelecionado;

    public InsumoView() {
        construirTela();
        controller.carregarTodos();
    }

    public InsumoController getController() {
        return controller;
    }

    public BorderPane getView() {
        return view;
    }

    private void construirTela() {
        // ---------- Tabela ----------
        TableColumn<Insumo, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(180);

        TableColumn<Insumo, Double> colPreco = new TableColumn<>("Preço Compra (R$)");
        colPreco.setCellValueFactory(new PropertyValueFactory<>("precoCompra"));
        colPreco.setCellFactory(col -> criarCelulaMoeda());
        colPreco.setPrefWidth(130);

        TableColumn<Insumo, Double> colQtd = new TableColumn<>("Qtd. Comprada");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidadeComprada"));
        colQtd.setPrefWidth(110);

        TableColumn<Insumo, Insumo.UnidadeMedida> colUnidade = new TableColumn<>("Unidade");
        colUnidade.setCellValueFactory(new PropertyValueFactory<>("unidadeMedida"));
        colUnidade.setPrefWidth(90);

        TableColumn<Insumo, Double> colRendimento = new TableColumn<>("Rendimento (%)");
        colRendimento.setCellValueFactory(new PropertyValueFactory<>("rendimentoPercentual"));
        colRendimento.setPrefWidth(110);

        TableColumn<Insumo, Double> colPorcao = new TableColumn<>("Tam. Porção");
        colPorcao.setCellValueFactory(new PropertyValueFactory<>("tamanhoPorcao"));
        colPorcao.setPrefWidth(100);

        TableColumn<Insumo, Double> colCustoPorcao = new TableColumn<>("Custo/Porção (R$)");
        colCustoPorcao.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(
                cell.getValue().getCustoPorcao()).asObject());
        colCustoPorcao.setCellFactory(col -> criarCelulaMoeda());
        colCustoPorcao.setPrefWidth(130);

        TableColumn<Insumo, String> colAtualizado = new TableColumn<>("Atualizado em");
        colAtualizado.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDataAtualizacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colAtualizado.setPrefWidth(100);

        tabela.getColumns().addAll(colNome, colPreco, colQtd, colUnidade, colRendimento, colPorcao, colCustoPorcao, colAtualizado);
        tabela.setItems(controller.getInsumosObservaveis());
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> preencherFormulario(novo));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ---------- Formulário ----------
        campoUnidade.getItems().addAll(Insumo.UnidadeMedida.values());
        campoUnidade.setValue(Insumo.UnidadeMedida.UNIDADE);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(15));

        int r = 0;
        form.addRow(r++, new Label("Nome do Insumo:"), campoNome);
        form.addRow(r++, new Label("Preço de Compra (R$):"), campoPreco);
        form.addRow(r++, new Label("Quantidade Comprada:"), campoQuantidade);
        form.addRow(r++, new Label("Unidade de Medida:"), campoUnidade);
        form.addRow(r++, new Label("Rendimento (%):"), campoRendimento);
        form.addRow(r++, new Label("Tamanho da Porção de Uso:"), campoTamanhoPorcao);

        labelCustoPorcaoPreview.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32; -fx-font-size: 14px;");
        form.add(labelCustoPorcaoPreview, 0, r++, 2, 1);

        // Recalcula o preview a cada digitação
        for (TextField tf : new TextField[]{campoPreco, campoQuantidade, campoRendimento, campoTamanhoPorcao}) {
            tf.textProperty().addListener((obs, old, novo) -> atualizarPreview());
        }

        Button btnNovo = new Button("Novo");
        Button btnSalvar = new Button("Salvar");
        Button btnExcluir = new Button("Excluir");
        Button btnAtualizarPreco = new Button("Atualizar Preço Rápido");

        btnNovo.setOnAction(e -> limparFormulario());
        btnSalvar.setOnAction(e -> salvar());
        btnExcluir.setOnAction(e -> excluir());
        btnAtualizarPreco.setOnAction(e -> atualizarPrecoRapido());

        HBox botoes = new HBox(10, btnNovo, btnSalvar, btnExcluir, btnAtualizarPreco);
        botoes.setAlignment(Pos.CENTER_LEFT);
        form.add(botoes, 0, r, 2, 1);

        Label tituloForm = new Label("Cadastro / Atualização de Insumo");
        tituloForm.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        VBox painelDireito = new VBox(10, tituloForm, form);
        painelDireito.setPadding(new Insets(10));
        painelDireito.setPrefWidth(400);

        VBox painelEsquerdo = new VBox(10, new Label("Insumos Cadastrados"), tabela);
        painelEsquerdo.setPadding(new Insets(10));
        VBox.setVgrow(tabela, Priority.ALWAYS);

        SplitPane split = new SplitPane(painelEsquerdo, painelDireito);
        split.setDividerPositions(0.62);
        view.setCenter(split);
    }

    private TableCell<Insumo, Double> criarCelulaMoeda() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : String.format(new Locale("pt", "BR"), "R$ %.2f", valor));
            }
        };
    }

    private void atualizarPreview() {
        try {
            double preco = parse(campoPreco.getText());
            double qtd = parse(campoQuantidade.getText());
            double rendimento = parse(campoRendimento.getText());
            double porcao = parse(campoTamanhoPorcao.getText());
            if (qtd > 0 && rendimento > 0) {
                double custoUnidade = preco / (qtd * (rendimento / 100.0));
                double custoPorcao = custoUnidade * porcao;
                labelCustoPorcaoPreview.setText(String.format(new Locale("pt", "BR"),
                        "Custo da porção: R$ %.4f", custoPorcao));
            }
        } catch (Exception ignored) {
            labelCustoPorcaoPreview.setText("Custo da porção: --");
        }
    }

    private double parse(String texto) {
        if (texto == null || texto.isBlank()) return 0;
        return Double.parseDouble(texto.replace(",", "."));
    }

    private void preencherFormulario(Insumo insumo) {
        this.insumoSelecionado = insumo;
        if (insumo == null) {
            limparFormulario();
            return;
        }
        campoNome.setText(insumo.getNome());
        campoPreco.setText(String.valueOf(insumo.getPrecoCompra()));
        campoQuantidade.setText(String.valueOf(insumo.getQuantidadeComprada()));
        campoUnidade.setValue(insumo.getUnidadeMedida());
        campoRendimento.setText(String.valueOf(insumo.getRendimentoPercentual()));
        campoTamanhoPorcao.setText(String.valueOf(insumo.getTamanhoPorcao()));
        atualizarPreview();
    }

    private void limparFormulario() {
        insumoSelecionado = null;
        tabela.getSelectionModel().clearSelection();
        campoNome.clear();
        campoPreco.clear();
        campoQuantidade.clear();
        campoUnidade.setValue(Insumo.UnidadeMedida.UNIDADE);
        campoRendimento.setText("100");
        campoTamanhoPorcao.clear();
        labelCustoPorcaoPreview.setText("Custo da porção: R$ 0,00");
    }

    private void salvar() {
        try {
            Insumo insumo = (insumoSelecionado != null) ? insumoSelecionado : new Insumo();
            insumo.setNome(campoNome.getText());
            insumo.setPrecoCompra(parse(campoPreco.getText()));
            insumo.setQuantidadeComprada(parse(campoQuantidade.getText()));
            insumo.setUnidadeMedida(campoUnidade.getValue());
            insumo.setRendimentoPercentual(parse(campoRendimento.getText()));
            insumo.setTamanhoPorcao(parse(campoTamanhoPorcao.getText()));

            controller.salvar(insumo);
            limparFormulario();
            mostrarInfo("Insumo salvo com sucesso!");
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        if (insumoSelecionado == null) {
            mostrarErro("Selecione um insumo na tabela para excluir.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir este insumo?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.YES) {
                try {
                    controller.excluir(insumoSelecionado);
                    limparFormulario();
                } catch (Exception e) {
                    mostrarErro(e.getMessage());
                }
            }
        });
    }

    private void atualizarPrecoRapido() {
        if (insumoSelecionado == null) {
            mostrarErro("Selecione um insumo na tabela para atualizar o preço.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(insumoSelecionado.getPrecoCompra()));
        dialog.setTitle("Atualizar Preço");
        dialog.setHeaderText("Novo preço de compra para: " + insumoSelecionado.getNome());
        dialog.setContentText("Preço (R$):");
        dialog.showAndWait().ifPresent(valor -> {
            try {
                controller.atualizarPreco(insumoSelecionado, parse(valor));
                limparFormulario();
                mostrarInfo("Preço atualizado!");
            } catch (Exception e) {
                mostrarErro(e.getMessage());
            }
        });
    }

    private void mostrarErro(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void mostrarInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
