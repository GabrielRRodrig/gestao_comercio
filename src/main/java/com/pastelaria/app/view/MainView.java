package com.pastelaria.app.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Janela principal da aplicação: organiza todas as telas em abas (Tabs).
 */
public class MainView {

    public void iniciar(Stage stage) {
        BorderPane root = new BorderPane();

        Label titulo = new Label("🥟 Gestão Financeira - Pastelaria");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 20));
        titulo.setPadding(new Insets(12, 16, 12, 16));
        root.setTop(titulo);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        InsumoView insumoView = new InsumoView();
        ProdutoView produtoView = new ProdutoView(insumoView.getController());
        MesaView mesaView = new MesaView(produtoView.getController());
        GastoView gastoView = new GastoView();
        DashboardView dashboardView = new DashboardView();

        Tab tabInsumos = new Tab("Insumos", insumoView.getView());
        Tab tabProdutos = new Tab("Produtos (Ficha Técnica)", produtoView.getView());
        Tab tabMesas = new Tab("Mesas / PDV", mesaView.getView());
        Tab tabGastos = new Tab("Gastos", gastoView.getView());
        Tab tabDashboard = new Tab("Dashboard", dashboardView.getView());

        tabPane.getTabs().addAll(tabInsumos, tabProdutos, tabMesas, tabGastos, tabDashboard);

        // Sempre que o usuário for para a aba de Produtos, atualiza a lista de insumos disponíveis
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == tabProdutos) {
                insumoView.getController().carregarTodos();
                produtoView.atualizarComboInsumos();
            } else if (newTab == tabMesas) {
                produtoView.getController().carregarTodos();
                mesaView.atualizarComboProdutos();
                mesaView.getController().carregarMesasAbertas();
            } else if (newTab == tabDashboard) {
                dashboardView.atualizar();
            }
        });

        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1150, 720);
        stage.setTitle("Gestão Financeira - Pastelaria");
        stage.setScene(scene);
        stage.show();
    }
}
