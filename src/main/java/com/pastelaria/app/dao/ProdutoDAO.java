package com.pastelaria.app.dao;

import com.pastelaria.app.model.Insumo;
import com.pastelaria.app.model.Produto;
import com.pastelaria.app.model.ProdutoInsumo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private final InsumoDAO insumoDAO = new InsumoDAO();

    public int inserir(Produto produto) {
        String sql = "INSERT INTO produtos (nome, margem_percentual, preco_venda) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produto.getNome());
            ps.setDouble(2, produto.getMargemPercentual());
            ps.setDouble(3, produto.getPrecoVenda());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    produto.setId(id);
                    salvarFichaTecnica(produto);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir produto: " + e.getMessage(), e);
        }
        return -1;
    }

    public void atualizar(Produto produto) {
        String sql = "UPDATE produtos SET nome=?, margem_percentual=?, preco_venda=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produto.getNome());
            ps.setDouble(2, produto.getMargemPercentual());
            ps.setDouble(3, produto.getPrecoVenda());
            ps.setInt(4, produto.getId());
            ps.executeUpdate();
            salvarFichaTecnica(produto);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }

    /** Apaga a ficha técnica antiga e regrava a atual (forma simples e segura de sincronizar). */
    private void salvarFichaTecnica(Produto produto) {
        String delete = "DELETE FROM produto_insumos WHERE produto_id=?";
        String insert = "INSERT INTO produto_insumos (produto_id, insumo_id, quantidade_porcoes) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement psDel = conn.prepareStatement(delete)) {
                psDel.setInt(1, produto.getId());
                psDel.executeUpdate();
            }
            try (PreparedStatement psIns = conn.prepareStatement(insert)) {
                for (ProdutoInsumo pi : produto.getFichaTecnica()) {
                    psIns.setInt(1, produto.getId());
                    psIns.setInt(2, pi.getInsumo().getId());
                    psIns.setDouble(3, pi.getQuantidadePorcoes());
                    psIns.addBatch();
                }
                psIns.executeBatch();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar ficha técnica: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM produtos WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir produto: " + e.getMessage(), e);
        }
    }

    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos ORDER BY nome";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Produto p = mapear(rs);
                p.setFichaTecnica(carregarFichaTecnica(p.getId()));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar produtos: " + e.getMessage(), e);
        }
        return lista;
    }

    private List<ProdutoInsumo> carregarFichaTecnica(int produtoId) {
        List<ProdutoInsumo> lista = new ArrayList<>();
        String sql = "SELECT * FROM produto_insumos WHERE produto_id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Insumo insumo = insumoDAO.buscarPorId(rs.getInt("insumo_id"));
                    ProdutoInsumo pi = new ProdutoInsumo(
                            rs.getInt("id"), produtoId, insumo, rs.getDouble("quantidade_porcoes"));
                    lista.add(pi);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao carregar ficha técnica: " + e.getMessage(), e);
        }
        return lista;
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getDouble("margem_percentual"),
                rs.getDouble("preco_venda")
        );
    }
}
