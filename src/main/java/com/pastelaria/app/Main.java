package com.pastelaria.app;

import com.pastelaria.app.dao.DatabaseManager;
import com.pastelaria.app.view.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Ponto de entrada da aplicação de Gestão Financeira para Pastelaria.
 * Ao iniciar, garante que o banco de dados SQLite (pastelaria.db) e suas
 * tabelas existam, e então abre a janela principal com as abas do sistema.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Garante que o banco de dados e as tabelas existam antes de tudo
        DatabaseManager.inicializarBanco();

        MainView mainView = new MainView();
        mainView.iniciar(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
