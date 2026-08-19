package com.pastelaria.app.dao;

import com.pastelaria.app.model.ItemMesa;
import com.pastelaria.app.model.Mesa;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MesaDAO {

    public int abrirMesa(Mesa mesa) {
        String sql = "INSERT INTO mesas (identificacao, status, data_abertura, total_faturado, total_custo, lucro) VALUES (?, ?, ?, 0, 0, 0)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mesa.getIdentificacao());
            ps.setString(2, Mesa.Status.ABERTA.name());
            ps.setString(3, mesa.getDataAbertura().toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao abrir mesa: " + e.getMessage(), e);
        }
        return -1;
    }

    public void adicionarItem(ItemMesa item) {
        String sql = """
            INSERT INTO itens_mesa (mesa_id, produto_id, produto_nome, quantidade, preco_venda_unitario, custo_unitario)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getMesaId());
            ps.setInt(2, item.getProdutoId());
            ps.setString(3, item.getProdutoNome());
            ps.setInt(4, item.getQuantidade());
            ps.setDouble(5, item.getPrecoVendaUnitario());
            ps.setDouble(6, item.getCustoUnitario());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao adicionar item à mesa: " + e.getMessage(), e);
        }
    }

    public void removerItem(int itemId) {
        String sql = "DELETE FROM itens_mesa WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover item: " + e.getMessage(), e);
        }
    }

    public List<ItemMesa> listarItens(int mesaId) {
        List<ItemMesa> lista = new ArrayList<>();
        String sql = "SELECT * FROM itens_mesa WHERE mesa_id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mesaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ItemMesa(
                            rs.getInt("id"), rs.getInt("mesa_id"), rs.getInt("produto_id"),
                            rs.getString("produto_nome"), rs.getInt("quantidade"),
                            rs.getDouble("preco_venda_unitario"), rs.getDouble("custo_unitario")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar itens da mesa: " + e.getMessage(), e);
        }
        return lista;
    }

    /** Fecha a mesa, gravando os totais finais (faturamento, custo e lucro). */
    public void fecharMesa(Mesa mesa) {
        String sql = """
            UPDATE mesas SET status=?, data_fechamento=?, total_faturado=?, total_custo=?, lucro=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Mesa.Status.FECHADA.name());
            ps.setString(2, LocalDateTime.now().toString());
            ps.setDouble(3, mesa.getTotalFaturado());
            ps.setDouble(4, mesa.getTotalCusto());
            ps.setDouble(5, mesa.getLucro());
            ps.setInt(6, mesa.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao fechar mesa: " + e.getMessage(), e);
        }
    }

    public List<Mesa> listarAbertas() {
        return listarPorStatus(Mesa.Status.ABERTA);
    }

    public List<Mesa> listarFechadasPorPeriodo(LocalDate inicio, LocalDate fim) {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT * FROM mesas WHERE status='FECHADA' AND date(data_fechamento) BETWEEN ? AND ? ORDER BY data_fechamento DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inicio.toString());
            ps.setString(2, fim.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar mesas fechadas: " + e.getMessage(), e);
        }
        return lista;
    }

    private List<Mesa> listarPorStatus(Mesa.Status status) {
        List<Mesa> lista = new ArrayList<>();
        String sql = "SELECT * FROM mesas WHERE status=? ORDER BY data_abertura DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar mesas: " + e.getMessage(), e);
        }
        return lista;
    }

    private Mesa mapear(ResultSet rs) throws SQLException {
        String dataFechStr = rs.getString("data_fechamento");
        Mesa mesa = new Mesa(
                rs.getInt("id"),
                rs.getString("identificacao"),
                Mesa.Status.valueOf(rs.getString("status")),
                LocalDateTime.parse(rs.getString("data_abertura")),
                dataFechStr != null ? LocalDateTime.parse(dataFechStr) : null,
                rs.getDouble("total_faturado"),
                rs.getDouble("total_custo"),
                rs.getDouble("lucro")
        );
        mesa.setItens(listarItens(mesa.getId()));
        return mesa;
    }
}
