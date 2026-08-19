package com.pastelaria.app.dao;

import com.pastelaria.app.model.Gasto;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GastoDAO {

    public int inserir(Gasto gasto) {
        String sql = "INSERT INTO gastos (descricao, valor, data, categoria) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, gasto.getDescricao());
            ps.setDouble(2, gasto.getValor());
            ps.setString(3, gasto.getData().toString());
            ps.setString(4, gasto.getCategoria());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir gasto: " + e.getMessage(), e);
        }
        return -1;
    }

    public void excluir(int id) {
        String sql = "DELETE FROM gastos WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir gasto: " + e.getMessage(), e);
        }
    }

    public List<Gasto> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        List<Gasto> lista = new ArrayList<>();
        String sql = "SELECT * FROM gastos WHERE data BETWEEN ? AND ? ORDER BY data DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inicio.toString());
            ps.setString(2, fim.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Gasto(
                            rs.getInt("id"), rs.getString("descricao"), rs.getDouble("valor"),
                            LocalDate.parse(rs.getString("data")), rs.getString("categoria")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar gastos: " + e.getMessage(), e);
        }
        return lista;
    }
}
