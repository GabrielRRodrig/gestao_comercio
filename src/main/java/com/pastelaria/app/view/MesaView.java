package com.pastelaria.app.view;

import com.pastelaria.app.controller.MesaController;
import com.pastelaria.app.controller.ProdutoController;
import com.pastelaria.app.model.ItemMesa;
import com.pastelaria.app.model.Mesa;
import com.pastelaria.app.model.Produto;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.Locale;

/**
 * Tela de Gestão de Pedidos (Mesas/PDV): abrir mesas, lançar produtos
 * vendidos e fechar a mesa, registrando o lucro obtido.
 */
public class MesaView {

    private final MesaController controller = new MesaController();
    private final ProdutoController produtoController;
    private final BorderPane view = new BorderPane();

    private final ListView<Mesa> listaMesas = new ListView<>();
    private final TableView<ItemMesa> tabelaItens = new TableView<>();
    private final ObservableList<ItemMesa> itensObservaveis = FXCollections.observableArrayList();

    private final ComboBox<Produto> comboProduto = new ComboBox<>();
    private final TextField campoQuantidade = new TextField("1");

    private final Label labelFaturado = new Label("Faturado: R$ 0,00");
    private final Label labelCusto = new Label("Custo: R$ 0,00");
    private final Label labelLucro = new Label("Lucro: R$ 0,00");

    private Mesa mesaSelecionada;

    public MesaView(ProdutoController produtoController) {
        this.produtoController = produtoController;
        construirTela();
        controller.carregarMesasAbertas();
    }

    public MesaController getController() {
        return controller;
    }

    public BorderPane getView() {
        return view;
    }

    public void atualizarComboProdutos() {
        comboProduto.setItems(produtoController.getProdutosObservaveis());
    }

    private void construirTela() {
        // ---------- Lista de Mesas Abertas (esquerda) ----------
        listaMesas.setItems(controller.getMesasAbertasObservaveis());
        listaMesas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> selecionarMesa(novo));

        Button btnAbrirMesa = new Button("+ Abrir Nova Mesa/Comanda");
        btnAbrirMesa.setMaxWidth(Double.MAX_VALUE);
        btnAbrirMesa.setOnAction(e -> abrirNovaMesa());

        VBox painelEsquerdo = new VBox(10, new Label("Mesas Abertas"), btnAbrirMesa, listaMesas);
        painelEsquerdo.setPadding(new Insets(10));
        painelEsquerdo.setPrefWidth(260);
        VBox.setVgrow(listaMesas, Priority.ALWAYS);

        // ---------- Detalhe da mesa selecionada (direita) ----------
        TableColumn<ItemMesa, String> colProduto = new TableColumn<>("Produto");
        colProduto.setCellValueFactory(new PropertyValueFactory<>("produtoNome"));
        colProduto.setPrefWidth(180);

        TableColumn<ItemMesa, Integer> colQtd = new TableColumn<>("Qtd.");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colQtd.setPrefWidth(60);

        TableColumn<ItemMesa, Double> colPrecoUnit = new TableColumn<>("Preço Unit. (R$)");
        colPrecoUnit.setCellValueFactory(new PropertyValueFactory<>("precoVendaUnitario"));
        colPrecoUnit.setCellFactory(col -> celulaMoeda());
        colPrecoUnit.setPrefWidth(110);

        TableColumn<ItemMesa, Double> colSubtotal = new TableColumn<>("Subtotal (R$)");
        colSubtotal.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getSubtotalVenda()).asObject());
        colSubtotal.setCellFactory(col -> celulaMoeda());
        colSubtotal.setPrefWidth(110);

        TableColumn<ItemMesa, Double> colLucroItem = new TableColumn<>("Lucro (R$)");
        colLucroItem.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getSubtotalLucro()).asObject());
        colLucroItem.setCellFactory(col -> celulaMoeda());
        colLucroItem.setPrefWidth(100);

        tabelaItens.getColumns().addAll(colProduto, colQtd, colPrecoUnit, colSubtotal, colLucroItem);
        tabelaItens.setItems(itensObservaveis);
        tabelaItens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRemoverItem = new Button("Remover Item Selecionado");
        btnRemoverItem.setOnAction(e -> removerItem());

        HBox linhaAdicionar = new HBox(8,
                new Label("Produto:"), comboProduto,
                new Label("Qtd:"), campoQuantidade);
        linhaAdicionar.setAlignment(Pos.CENTER_LEFT);
        comboProduto.setPrefWidth(220);
        campoQuantidade.setPrefWidth(60);

        Button btnAdicionarProduto = new Button("+ Adicionar à Mesa");
        btnAdicionarProduto.setOnAction(e -> adicionarProduto());

        HBox totais = new HBox(20, labelFaturado, labelCusto, labelLucro);
        totais.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10; -fx-background-color: #f0f4f0; -fx-background-radius: 6;");

        Button btnFecharMesa = new Button("FECHAR MESA");
        btnFecharMesa.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold;");
        btnFecharMesa.setOnAction(e -> fecharMesa());

        VBox painelDireito = new VBox(10,
                new Label("Detalhe da Mesa Selecionada"),
                linhaAdicionar, btnAdicionarProduto,
                tabelaItens, btnRemoverItem,
                totais, btnFecharMesa);
        painelDireito.setPadding(new Insets(10));
        VBox.setVgrow(tabelaItens, Priority.ALWAYS);

        SplitPane split = new SplitPane(painelEsquerdo, painelDireito);
        split.setDividerPositions(0.28);
        view.setCenter(split);

        atualizarTotaisLabel(null);
    }

    private void abrirNovaMesa() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Abrir Mesa/Comanda");
        dialog.setHeaderText("Identificação da nova mesa/comanda");
        dialog.setContentText("Ex: Mesa 01, Comanda 12...");
        dialog.showAndWait().ifPresent(identificacao -> {
            try {
                controller.abrirMesa(identificacao);
            } catch (Exception e) {
                mostrarErro(e.getMessage());
            }
        });
    }

    private void selecionarMesa(Mesa mesa) {
        this.mesaSelecionada = mesa;
        if (mesa == null) {
            itensObservaveis.clear();
            atualizarTotaisLabel(null);
            return;
        }
        controller.recarregarItens(mesa);
        itensObservaveis.setAll(mesa.getItens());
        atualizarTotaisLabel(mesa);
    }

    private void adicionarProduto() {
        if (mesaSelecionada == null) {
            mostrarErro("Selecione uma mesa aberta primeiro.");
            return;
        }
        try {
            Produto produto = comboProduto.getValue();
            if (produto == null) throw new IllegalArgumentException("Selecione um produto.");
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());

            controller.adicionarProdutoNaMesa(mesaSelecionada, produto, quantidade);
            itensObservaveis.setAll(mesaSelecionada.getItens());
            atualizarTotaisLabel(mesaSelecionada);
            campoQuantidade.setText("1");
        } catch (NumberFormatException e) {
            mostrarErro("Informe uma quantidade válida (número inteiro).");
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void removerItem() {
        if (mesaSelecionada == null) return;
        ItemMesa item = tabelaItens.getSelectionModel().getSelectedItem();
        if (item == null) {
            mostrarErro("Selecione um item para remover.");
            return;
        }
        controller.removerItem(mesaSelecionada, item);
        itensObservaveis.setAll(mesaSelecionada.getItens());
        atualizarTotaisLabel(mesaSelecionada);
    }

    private void fecharMesa() {
        if (mesaSelecionada == null) {
            mostrarErro("Selecione uma mesa para fechar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Deseja fechar a mesa \"" + mesaSelecionada.getIdentificacao() + "\"? Essa ação registrará a venda e não poderá ser desfeita por aqui.",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                try {
                    controller.fecharMesa(mesaSelecionada);
                    Locale ptBr = new Locale("pt", "BR");
                    mostrarInfo(String.format(ptBr,
                            "Mesa fechada com sucesso!\nFaturado: R$ %.2f\nCusto: R$ %.2f\nLucro: R$ %.2f",
                            mesaSelecionada.getTotalFaturado(), mesaSelecionada.getTotalCusto(), mesaSelecionada.getLucro()));
                    mesaSelecionada = null;
                    itensObservaveis.clear();
                    atualizarTotaisLabel(null);
                } catch (Exception e) {
                    mostrarErro(e.getMessage());
                }
            }
        });
    }

    private void atualizarTotaisLabel(Mesa mesa) {
        Locale ptBr = new Locale("pt", "BR");
        if (mesa == null) {
            labelFaturado.setText("Faturado: R$ 0,00");
            labelCusto.setText("Custo: R$ 0,00");
            labelLucro.setText("Lucro: R$ 0,00");
            return;
        }
        mesa.recalcularTotais();
        labelFaturado.setText(String.format(ptBr, "Faturado: R$ %.2f", mesa.getTotalFaturado()));
        labelCusto.setText(String.format(ptBr, "Custo: R$ %.2f", mesa.getTotalCusto()));
        labelLucro.setText(String.format(ptBr, "Lucro: R$ %.2f", mesa.getLucro()));
    }

    private TableCell<ItemMesa, Double> celulaMoeda() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : String.format(new Locale("pt", "BR"), "R$ %.2f", valor));
            }
        };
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
