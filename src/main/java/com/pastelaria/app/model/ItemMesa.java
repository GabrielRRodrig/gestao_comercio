package com.pastelaria.app.model;

/**
 * Um item lançado dentro de uma Mesa/Comanda (produto + quantidade).
 * Guarda uma "foto" (snapshot) do preço de venda e do custo no momento do
 * lançamento, para que alterações futuras no cadastro do produto não alterem
 * o histórico de vendas já registrado.
 */
public class ItemMesa {

    private int id;
    private int mesaId;
    private int produtoId;
    private String produtoNome;
    private int quantidade;
    private double precoVendaUnitario; // snapshot
    private double custoUnitario;      // snapshot

    public ItemMesa() {
    }

    public ItemMesa(int id, int mesaId, int produtoId, String produtoNome,
                     int quantidade, double precoVendaUnitario, double custoUnitario) {
        this.id = id;
        this.mesaId = mesaId;
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoVendaUnitario = precoVendaUnitario;
        this.custoUnitario = custoUnitario;
    }

    public double getSubtotalVenda() { return precoVendaUnitario * quantidade; }
    public double getSubtotalCusto() { return custoUnitario * quantidade; }
    public double getSubtotalLucro() { return getSubtotalVenda() - getSubtotalCusto(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMesaId() { return mesaId; }
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }

    public int getProdutoId() { return produtoId; }
    public void setProdutoId(int produtoId) { this.produtoId = produtoId; }

    public String getProdutoNome() { return produtoNome; }
    public void setProdutoNome(String produtoNome) { this.produtoNome = produtoNome; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getPrecoVendaUnitario() { return precoVendaUnitario; }
    public void setPrecoVendaUnitario(double precoVendaUnitario) { this.precoVendaUnitario = precoVendaUnitario; }

    public double getCustoUnitario() { return custoUnitario; }
    public void setCustoUnitario(double custoUnitario) { this.custoUnitario = custoUnitario; }
}
