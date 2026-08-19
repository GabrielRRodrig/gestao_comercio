package com.pastelaria.app.dao;

import com.pastelaria.app.model.Insumo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InsumoDAO {

    public int inserir(Insumo insumo) {
        String sql = """
            INSERT INTO insumos (nome, preco_compra, quantidade_comprada, unidade_medida,
                                  rendimento_percentual, tamanho_porcao, data_atualizacao)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(ps, insumo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir insumo: " + e.getMessage(), e);
        }
        return -1;
    }

    public void atualizar(Insumo insumo) {
        String sql = """
            UPDATE insumos SET nome=?, preco_compra=?, quantidade_comprada=?, unidade_medida=?,
                                rendimento_percentual=?, tamanho_porcao=?, data_atualizacao=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencherParametros(ps, insumo);
            ps.setInt(8, insumo.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar insumo: " + e.getMessage(), e);
        }
    }

    /** Atalho para atualizar rapidamente apenas o preço de compra (o insumo varia dia a dia). */
    public void atualizarPreco(int id, double novoPreco) {
        String sql = "UPDATE insumos SET preco_compra=?, data_atualizacao=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, novoPreco);
            ps.setString(2, LocalDate.now().toString());
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar preço do insumo: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM insumos WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir insumo (verifique se ele não está em uso em algum produto): " + e.getMessage(), e);
        }
    }

    public List<Insumo> listarTodos() {
        List<Insumo> lista = new ArrayList<>();
        String sql = "SELECT * FROM insumos ORDER BY nome";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar insumos: " + e.getMessage(), e);
        }
        return lista;
    }

    public Insumo buscarPorId(int id) {
        String sql = "SELECT * FROM insumos WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar insumo: " + e.getMessage(), e);
        }
        return null;
    }

    private void preencherParametros(PreparedStatement ps, Insumo insumo) throws SQLException {
        ps.setString(1, insumo.getNome());
        ps.setDouble(2, insumo.getPrecoCompra());
        ps.setDouble(3, insumo.getQuantidadeComprada());
        ps.setString(4, insumo.getUnidadeMedida().name());
        ps.setDouble(5, insumo.getRendimentoPercentual());
        ps.setDouble(6, insumo.getTamanhoPorcao());
        ps.setString(7, insumo.getDataAtualizacao().toString());
    }

    private Insumo mapear(ResultSet rs) throws SQLException {
        return new Insumo(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getDouble("preco_compra"),
                rs.getDouble("quantidade_comprada"),
                Insumo.UnidadeMedida.valueOf(rs.getString("unidade_medida")),
                rs.getDouble("rendimento_percentual"),
                rs.getDouble("tamanho_porcao"),
                LocalDate.parse(rs.getString("data_atualizacao"))
        );
    }
}
