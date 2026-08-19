package com.pastelaria.app.model;

/**
 * Representa um item da "Ficha Técnica" de um Produto: um Insumo utilizado
 * em determinada quantidade de porções.
 *
 * Ex: Produto "Pastel de Carne" usa 1x a porção de Carne (50g) e 1x a porção
 * de Massa. quantidadePorcoes permite valores fracionários (ex: 0.5 porção).
 */
public class ProdutoInsumo {

    private int id;
    private int produtoId;
    private Insumo insumo;          // referência em memória para exibição/cálculo
    private double quantidadePorcoes;

    public ProdutoInsumo() {
    }

    public ProdutoInsumo(int id, int produtoId, Insumo insumo, double quantidadePorcoes) {
        this.id = id;
        this.produtoId = produtoId;
        this.insumo = insumo;
        this.quantidadePorcoes = quantidadePorcoes;
    }

    /** Custo que este item de insumo agrega ao produto. */
    public double getCustoItem() {
        if (insumo == null) return 0;
        return insumo.getCustoPorcao() * quantidadePorcoes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProdutoId() { return produtoId; }
    public void setProdutoId(int produtoId) { this.produtoId = produtoId; }

    public Insumo getInsumo() { return insumo; }
    public void setInsumo(Insumo insumo) { this.insumo = insumo; }

    public double getQuantidadePorcoes() { return quantidadePorcoes; }
    public void setQuantidadePorcoes(double quantidadePorcoes) { this.quantidadePorcoes = quantidadePorcoes; }
}
