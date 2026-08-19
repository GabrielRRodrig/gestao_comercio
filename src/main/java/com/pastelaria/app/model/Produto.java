package com.pastelaria.app.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um Produto Final (ex: "Creme de Maracujá", "Pastel de Carne"),
 * composto por uma ficha técnica (lista de ProdutoInsumo).
 *
 * REGRAS:
 *   custoTotal      = soma do custo de todos os itens da ficha técnica
 *   precoSugerido   = custoTotal * (1 + margemPercentual / 100)
 *   lucroUnitario   = precoVenda - custoTotal
 */
public class Produto {

    private int id;
    private String nome;
    private double margemPercentual; // padrão 30%
    private double precoVenda;       // definido manualmente pelo usuário
    private List<ProdutoInsumo> fichaTecnica = new ArrayList<>();

    public Produto() {
        this.margemPercentual = 30.0;
    }

    public Produto(int id, String nome, double margemPercentual, double precoVenda) {
        this.id = id;
        this.nome = nome;
        this.margemPercentual = margemPercentual;
        this.precoVenda = precoVenda;
    }

    public double getCustoTotal() {
        double total = 0;
        for (ProdutoInsumo pi : fichaTecnica) {
            total += pi.getCustoItem();
        }
        return total;
    }

    public double getPrecoSugerido() {
        return getCustoTotal() * (1 + margemPercentual / 100.0);
    }

    public double getLucroUnitario() {
        return precoVenda - getCustoTotal();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getMargemPercentual() { return margemPercentual; }
    public void setMargemPercentual(double margemPercentual) { this.margemPercentual = margemPercentual; }

    public double getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(double precoVenda) { this.precoVenda = precoVenda; }

    public List<ProdutoInsumo> getFichaTecnica() { return fichaTecnica; }
    public void setFichaTecnica(List<ProdutoInsumo> fichaTecnica) { this.fichaTecnica = fichaTecnica; }

    @Override
    public String toString() {
        return nome; // usado em ComboBox
    }
}
