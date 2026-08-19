package com.pastelaria.app.model;

import java.time.LocalDate;

/**
 * Representa um Insumo (matéria-prima ou embalagem) comprado pelo negócio.
 *
 * REGRA DE NEGÓCIO (cálculo do custo por porção de uso):
 *
 *   custoPorUnidadeUtil = precoCompra / (quantidadeComprada * (rendimentoPercentual / 100))
 *   custoPorcao         = custoPorUnidadeUtil * tamanhoPorcao
 *
 * Exemplo 1 (canudo): preco=16.00, qtdComprada=50, rendimento=100%, porcao=1
 *   custoPorUnidadeUtil = 16 / (50 * 1.0) = 0.32
 *   custoPorcao         = 0.32 * 1        = 0.32   -> R$ 0,32 ✔
 *
 * Exemplo 2 (carne): preco=32.00, qtdComprada=1000(g), rendimento=90%, porcao=50(g)
 *   custoPorUnidadeUtil = 32 / (1000 * 0.9) = 0.035555...
 *   custoPorcao         = 0.035555... * 50  = 1.7778  -> R$ 1,78 ✔
 */
public class Insumo {

    public enum UnidadeMedida {
        UNIDADE, GRAMAS, LITROS
    }

    private int id;
    private String nome;
    private double precoCompra;
    private double quantidadeComprada;
    private UnidadeMedida unidadeMedida;
    private double rendimentoPercentual; // ex: 100.0 = 100%, 90.0 = 90%
    private double tamanhoPorcao;        // tamanho da porção usada nas receitas
    private LocalDate dataAtualizacao;

    public Insumo() {
        this.rendimentoPercentual = 100.0;
        this.dataAtualizacao = LocalDate.now();
    }

    public Insumo(int id, String nome, double precoCompra, double quantidadeComprada,
                  UnidadeMedida unidadeMedida, double rendimentoPercentual,
                  double tamanhoPorcao, LocalDate dataAtualizacao) {
        this.id = id;
        this.nome = nome;
        this.precoCompra = precoCompra;
        this.quantidadeComprada = quantidadeComprada;
        this.unidadeMedida = unidadeMedida;
        this.rendimentoPercentual = rendimentoPercentual;
        this.tamanhoPorcao = tamanhoPorcao;
        this.dataAtualizacao = dataAtualizacao;
    }

    /** Custo de cada unidade "útil" do insumo, já descontando a perda do rendimento. */
    public double getCustoPorUnidadeUtil() {
        double quantidadeUtil = quantidadeComprada * (rendimentoPercentual / 100.0);
        if (quantidadeUtil <= 0) return 0;
        return precoCompra / quantidadeUtil;
    }

    /** Custo da porção de uso definida (a que entra na ficha técnica do produto). */
    public double getCustoPorcao() {
        return getCustoPorUnidadeUtil() * tamanhoPorcao;
    }

    // ---------- Getters e Setters ----------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getPrecoCompra() { return precoCompra; }
    public void setPrecoCompra(double precoCompra) {
        this.precoCompra = precoCompra;
        this.dataAtualizacao = LocalDate.now();
    }

    public double getQuantidadeComprada() { return quantidadeComprada; }
    public void setQuantidadeComprada(double quantidadeComprada) { this.quantidadeComprada = quantidadeComprada; }

    public UnidadeMedida getUnidadeMedida() { return unidadeMedida; }
    public void setUnidadeMedida(UnidadeMedida unidadeMedida) { this.unidadeMedida = unidadeMedida; }

    public double getRendimentoPercentual() { return rendimentoPercentual; }
    public void setRendimentoPercentual(double rendimentoPercentual) { this.rendimentoPercentual = rendimentoPercentual; }

    public double getTamanhoPorcao() { return tamanhoPorcao; }
    public void setTamanhoPorcao(double tamanhoPorcao) { this.tamanhoPorcao = tamanhoPorcao; }

    public LocalDate getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDate dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }

    @Override
    public String toString() {
        return nome; // usado em ComboBox
    }
}
