package com.pastelaria.app.model;

import java.time.LocalDate;

/**
 * Representa uma despesa/gasto do negócio (ex: compra de 2kg de carne por R$64,00),
 * usada para cruzar com o faturamento e apurar o fluxo de caixa real.
 */
public class Gasto {

    private int id;
    private String descricao;
    private double valor;
    private LocalDate data;
    private String categoria; // ex: "Insumo", "Embalagem", "Fixo", "Outro"

    public Gasto() {
        this.data = LocalDate.now();
        this.categoria = "Insumo";
    }

    public Gasto(int id, String descricao, double valor, LocalDate data, String categoria) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
