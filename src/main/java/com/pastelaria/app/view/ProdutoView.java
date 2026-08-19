package com.pastelaria.app.view;

import com.pastelaria.app.controller.InsumoController;
import com.pastelaria.app.controller.ProdutoController;
import com.pastelaria.app.model.Insumo;
import com.pastelaria.app.model.Produto;
import com.pastelaria.app.model.ProdutoInsumo;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.Locale;

/**
 * Tela de Ficha Técnica e Montagem de Produtos:
 * o usuário monta um "Produto Final" adicionando Insumos (com a quantidade
 * de porções usadas), e o sistema calcula Custo Total, Preço Sugerido
 * (custo + margem) e Lucro Unitário (preço de venda - custo total).
 */
public class ProdutoView {

    private final ProdutoController controller = new ProdutoController();
    private final InsumoController insumoController;
    private final BorderPane view = new BorderPane();

    private final TableView<Produto> tabelaProdutos = new TableView<>();
    private final TableView<ProdutoInsumo> tabelaFicha = new TableView<>();
    private final ObservableList<ProdutoInsumo> fichaTecnicaAtual = FXCollections.observableArrayList();

    private final TextField campoNome = new TextField();
    private final TextField campoMargem = new TextField("30");
    private final TextField campoPrecoVenda = new TextField();
    private final ComboBox<Insumo> comboInsumo = new ComboBox<>();
    private final TextField campoQuantidadePorcoes = new TextField("1");

    private final Label labelCustoTotal = new Label("Custo Total: R$ 0,00");
    private final Label labelPrecoSugerido = new Label("Preço Sugerido: R$ 0,00");
    private final Label labelLucroUnitario = new Label("Lucro Unitário: R$ 0,00");

    private Produto produtoSelecionado;

    public ProdutoView(InsumoController insumoController) {
        this.insumoController = insumoController;
        construirTela();
        controller.carregarTodos();
    }

    public ProdutoController getController() {
        return controller;
    }

    public BorderPane getView() {
        return view;
    }

    public void atualizarComboInsumos() {
        comboInsumo.setItems(insumoController.getInsumosObservaveis());
    }

    private void construirTela() {
        // ---------- Tabela de Produtos ----------
        TableColumn<Produto, String> colNome = new TableColumn<>("Produto");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(160);

        TableColumn<Produto, Double> colCusto = new TableColumn<>("Custo Total (R$)");
        colCusto.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCustoTotal()).asObject());
        colCusto.setCellFactory(col -> celulaMoeda());
        colCusto.setPrefWidth(120);

        TableColumn<Produto, Double> colMargem = new TableColumn<>("Margem (%)");
        colMargem.setCellValueFactory(new PropertyValueFactory<>("margemPercentual"));
        colMargem.setPrefWidth(90);

        TableColumn<Produto, Double> colSugerido = new TableColumn<>("Preço Sugerido (R$)");
        colSugerido.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getPrecoSugerido()).asObject());
        colSugerido.setCellFactory(col -> celulaMoeda());
        colSugerido.setPrefWidth(130);

        TableColumn<Produto, Double> colVenda = new TableColumn<>("Preço de Venda (R$)");
        colVenda.setCellValueFactory(new PropertyValueFactory<>("precoVenda"));
        colVenda.setCellFactory(col -> celulaMoeda());
        colVenda.setPrefWidth(130);

        TableColumn<Produto, Double> colLucro = new TableColumn<>("Lucro Unit. (R$)");
        colLucro.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getLucroUnitario()).asObject());
        colLucro.setCellFactory(col -> celulaMoeda());
        colLucro.setPrefWidth(110);

        tabelaProdutos.getColumns().addAll(colNome, colCusto, colMargem, colSugerido, colVenda, colLucro);
        tabelaProdutos.setItems(controller.getProdutosObservaveis());
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> preencherFormulario(novo));
        tabelaProdutos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ---------- Tabela da Ficha Técnica (itens do produto em edição) ----------
        TableColumn<ProdutoInsumo, String> colInsumo = new TableColumn<>("Insumo");
        colInsumo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInsumo().getNome()));
        colInsumo.setPrefWidth(150);

        TableColumn<ProdutoInsumo, Double> colQtdPorcoes = new TableColumn<>("Qtd. Porções");
        colQtdPorcoes.setCellValueFactory(new PropertyValueFactory<>("quantidadePorcoes"));
        colQtdPorcoes.setPrefWidth(100);

        TableColumn<ProdutoInsumo, Double> colCustoItem = new TableColumn<>("Custo (R$)");
        colCustoItem.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCustoItem()).asObject());
        colCustoItem.setCellFactory(col -> new javafx.scene.control.TableCell<ProdutoInsumo, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("R$ %.2f", item));
                }
            }
        });
        colCustoItem.setPrefWidth(100);

        tabelaFicha.getColumns().addAll(colInsumo, colQtdPorcoes, colCustoItem);
        tabelaFicha.setItems(fichaTecnicaAtual);
        tabelaFicha.setPrefHeight(160);
        fichaTecnicaAtual.addListener((javafx.collections.ListChangeListener<ProdutoInsumo>) c -> atualizarPreviewCalculos());

        Button btnRemoverItem = new Button("Remover Insumo Selecionado");
        btnRemoverItem.setOnAction(e -> {
            ProdutoInsumo sel = tabelaFicha.getSelectionModel().getSelectedItem();
            if (sel != null) fichaTecnicaAtual.remove(sel);
        });

        // ---------- Formulário de adição de insumo à ficha técnica ----------
        HBox linhaAdicionarInsumo = new HBox(8,
                new Label("Insumo:"), comboInsumo,
                new Label("Qtd. Porções:"), campoQuantidadePorcoes);
        linhaAdicionarInsumo.setAlignment(Pos.CENTER_LEFT);
        comboInsumo.setPrefWidth(180);
        campoQuantidadePorcoes.setPrefWidth(70);

        Button btnAdicionarInsumo = new Button("+ Adicionar à Ficha Técnica");
        btnAdicionarInsumo.setOnAction(e -> adicionarInsumoNaFicha());

        VBox fichaBox = new VBox(6, new Label("Ficha Técnica (Insumos do Produto):"),
                linhaAdicionarInsumo, btnAdicionarInsumo, tabelaFicha, btnRemoverItem);

        // ---------- Formulário principal do produto ----------
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(15));

        campoMargem.textProperty().addListener((o, old, n) -> atualizarPreviewCalculos());
        campoPrecoVenda.textProperty().addListener((o, old, n) -> atualizarPreviewCalculos());

        int r = 0;
        form.addRow(r++, new Label("Nome do Produto:"), campoNome);
        form.addRow(r++, new Label("Margem de Segurança (%):"), campoMargem);
        form.addRow(r++, new Label("Preço de Venda (R$):"), campoPrecoVenda);
        form.add(fichaBox, 0, r++, 2, 1);

        VBox resumoBox = new VBox(4, labelCustoTotal, labelPrecoSugerido, labelLucroUnitario);
        resumoBox.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 8; -fx-background-color: #f0f4f0; -fx-background-radius: 6;");
        form.add(resumoBox, 0, r++, 2, 1);

        Button btnNovo = new Button("Novo");
        Button btnSalvar = new Button("Salvar Produto");
        Button btnExcluir = new Button("Excluir Produto");
        btnNovo.setOnAction(e -> limparFormulario());
        btnSalvar.setOnAction(e -> salvar());
        btnExcluir.setOnAction(e -> excluir());
        HBox botoes = new HBox(10, btnNovo, btnSalvar, btnExcluir);
        form.add(botoes, 0, r, 2, 1);

        ScrollPane scrollForm = new ScrollPane(form);
        scrollForm.setFitToWidth(true);

        VBox painelEsquerdo = new VBox(10, new Label("Produtos Cadastrados"), tabelaProdutos);
        painelEsquerdo.setPadding(new Insets(10));
        VBox.setVgrow(tabelaProdutos, Priority.ALWAYS);

        SplitPane split = new SplitPane(painelEsquerdo, scrollForm);
        split.setDividerPositions(0.55);
        view.setCenter(split);
    }

    private void adicionarInsumoNaFicha() {
        try {
            Insumo insumo = comboInsumo.getValue();
            if (insumo == null) throw new IllegalArgumentException("Selecione um insumo.");
            double qtdPorcoes = Double.parseDouble(campoQuantidadePorcoes.getText().replace(",", "."));
            if (qtdPorcoes <= 0) throw new IllegalArgumentException("A quantidade de porções deve ser maior que zero.");

            ProdutoInsumo item = new ProdutoInsumo();
            item.setInsumo(insumo);
            item.setQuantidadePorcoes(qtdPorcoes);
            fichaTecnicaAtual.add(item);
            campoQuantidadePorcoes.setText("1");
        } catch (NumberFormatException e) {
            mostrarErro("Informe uma quantidade de porções válida.");
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void atualizarPreviewCalculos() {
        double custoTotal = 0;
        for (ProdutoInsumo pi : fichaTecnicaAtual) custoTotal += pi.getCustoItem();

        double margem = parseSeguro(campoMargem.getText());
        double precoVenda = parseSeguro(campoPrecoVenda.getText());
        double precoSugerido = custoTotal * (1 + margem / 100.0);
        double lucro = precoVenda - custoTotal;

        Locale ptBr = new Locale("pt", "BR");
        labelCustoTotal.setText(String.format(ptBr, "Custo Total: R$ %.2f", custoTotal));
        labelPrecoSugerido.setText(String.format(ptBr, "Preço Sugerido (custo + margem): R$ %.2f", precoSugerido));
        labelLucroUnitario.setText(String.format(ptBr, "Lucro Unitário (venda - custo): R$ %.2f", lucro));
        labelLucroUnitario.setStyle(lucro >= 0 ? "-fx-text-fill: #2e7d32;" : "-fx-text-fill: #c62828;");
    }

    private double parseSeguro(String texto) {
        try {
            return (texto == null || texto.isBlank()) ? 0 : Double.parseDouble(texto.replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private TableCell<Produto, Double> celulaMoeda() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : String.format(new Locale("pt", "BR"), "R$ %.2f", valor));
            }
        };
    }

    private void preencherFormulario(Produto produto) {
        this.produtoSelecionado = produto;
        if (produto == null) {
            limparFormulario();
            return;
        }
        campoNome.setText(produto.getNome());
        campoMargem.setText(String.valueOf(produto.getMargemPercentual()));
        campoPrecoVenda.setText(String.valueOf(produto.getPrecoVenda()));
        fichaTecnicaAtual.setAll(produto.getFichaTecnica());
        atualizarPreviewCalculos();
    }

    private void limparFormulario() {
        produtoSelecionado = null;
        tabelaProdutos.getSelectionModel().clearSelection();
        campoNome.clear();
        campoMargem.setText("30");
        campoPrecoVenda.clear();
        fichaTecnicaAtual.clear();
        atualizarPreviewCalculos();
    }

    private void salvar() {
        try {
            Produto produto = (produtoSelecionado != null) ? produtoSelecionado : new Produto();
            produto.setNome(campoNome.getText());
            produto.setMargemPercentual(parseSeguro(campoMargem.getText()));
            produto.setPrecoVenda(parseSeguro(campoPrecoVenda.getText()));
            produto.setFichaTecnica(new java.util.ArrayList<>(fichaTecnicaAtual));

            controller.salvar(produto);
            limparFormulario();
            mostrarInfo("Produto salvo com sucesso!");
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        if (produtoSelecionado == null) {
            mostrarErro("Selecione um produto na tabela para excluir.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir este produto?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                try {
                    controller.excluir(produtoSelecionado);
                    limparFormulario();
                } catch (Exception e) {
                    mostrarErro(e.getMessage());
                }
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
