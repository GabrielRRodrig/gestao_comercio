package com.pastelaria.app.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Responsável por criar/gerenciar a conexão com o banco SQLite e garantir
 * que todas as tabelas necessárias existam. O arquivo pastelaria.db é
 * criado na raiz do projeto (diretório onde a aplicação é executada).
 */
public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:pastelaria.db";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    public static void inicializarBanco() {
        String sqlInsumos = """
            CREATE TABLE IF NOT EXISTS insumos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                preco_compra REAL NOT NULL,
                quantidade_comprada REAL NOT NULL,
                unidade_medida TEXT NOT NULL,
                rendimento_percentual REAL NOT NULL,
                tamanho_porcao REAL NOT NULL,
                data_atualizacao TEXT NOT NULL
            );
            """;

        String sqlProdutos = """
            CREATE TABLE IF NOT EXISTS produtos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                margem_percentual REAL NOT NULL,
                preco_venda REAL NOT NULL
            );
            """;

        String sqlProdutoInsumos = """
            CREATE TABLE IF NOT EXISTS produto_insumos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                produto_id INTEGER NOT NULL,
                insumo_id INTEGER NOT NULL,
                quantidade_porcoes REAL NOT NULL,
                FOREIGN KEY (produto_id) REFERENCES produtos(id) ON DELETE CASCADE,
                FOREIGN KEY (insumo_id) REFERENCES insumos(id)
            );
            """;

        String sqlMesas = """
            CREATE TABLE IF NOT EXISTS mesas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                identificacao TEXT NOT NULL,
                status TEXT NOT NULL,
                data_abertura TEXT NOT NULL,
                data_fechamento TEXT,
                total_faturado REAL NOT NULL DEFAULT 0,
                total_custo REAL NOT NULL DEFAULT 0,
                lucro REAL NOT NULL DEFAULT 0
            );
            """;

        String sqlItensMesa = """
            CREATE TABLE IF NOT EXISTS itens_mesa (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mesa_id INTEGER NOT NULL,
                produto_id INTEGER NOT NULL,
                produto_nome TEXT NOT NULL,
                quantidade INTEGER NOT NULL,
                preco_venda_unitario REAL NOT NULL,
                custo_unitario REAL NOT NULL,
                FOREIGN KEY (mesa_id) REFERENCES mesas(id) ON DELETE CASCADE
            );
            """;

        String sqlGastos = """
            CREATE TABLE IF NOT EXISTS gastos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                descricao TEXT NOT NULL,
                valor REAL NOT NULL,
                data TEXT NOT NULL,
                categoria TEXT
            );
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(sqlInsumos);
            stmt.execute(sqlProdutos);
            stmt.execute(sqlProdutoInsumos);
            stmt.execute(sqlMesas);
            stmt.execute(sqlItensMesa);
            stmt.execute(sqlGastos);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar o banco de dados: " + e.getMessage(), e);
        }
    }
}
