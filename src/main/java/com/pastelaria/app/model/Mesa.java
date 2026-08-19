package com.pastelaria.app.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma Mesa/Comanda de venda (PDV).
 * Enquanto ABERTA, pode receber novos itens. Ao ser fechada, os totais de
 * faturamento, custo e lucro são calculados e congelados no banco.
 */
public class Mesa {

    public enum Status { ABERTA, FECHADA }

    private int id;
    private String identificacao; // ex: "Mesa 01", "Comanda 12"
    private Status status;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataFechamento;
    private List<ItemMesa> itens = new ArrayList<>();

    // Congelados ao fechar (para relatórios rápidos sem recalcular itens sempre)
    private double totalFaturado;
    private double totalCusto;
    private double lucro;

    public Mesa() {
        this.status = Status.ABERTA;
        this.dataAbertura = LocalDateTime.now();
    }

    public Mesa(int id, String identificacao, Status status, LocalDateTime dataAbertura,
                LocalDateTime dataFechamento, double totalFaturado, double totalCusto, double lucro) {
        this.id = id;
        this.identificacao = identificacao;
        this.status = status;
        this.dataAbertura = dataAbertura;
        this.dataFechamento = dataFechamento;
        this.totalFaturado = totalFaturado;
        this.totalCusto = totalCusto;
        this.lucro = lucro;
    }

    /** Recalcula os totais em tempo real a partir dos itens (usado enquanto a mesa está aberta). */
    public void recalcularTotais() {
        double faturado = 0, custo = 0;
        for (ItemMesa i : itens) {
            faturado += i.getSubtotalVenda();
            custo += i.getSubtotalCusto();
        }
        this.totalFaturado = faturado;
        this.totalCusto = custo;
        this.lucro = faturado - custo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIdentificacao() { return identificacao; }
    public void setIdentificacao(String identificacao) { this.identificacao = identificacao; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }

    public LocalDateTime getDataFechamento() { return dataFechamento; }
    public void setDataFechamento(LocalDateTime dataFechamento) { this.dataFechamento = dataFechamento; }

    public List<ItemMesa> getItens() { return itens; }
    public void setItens(List<ItemMesa> itens) { this.itens = itens; }

    public double getTotalFaturado() { return totalFaturado; }
    public void setTotalFaturado(double totalFaturado) { this.totalFaturado = totalFaturado; }

    public double getTotalCusto() { return totalCusto; }
    public void setTotalCusto(double totalCusto) { this.totalCusto = totalCusto; }

    public double getLucro() { return lucro; }
    public void setLucro(double lucro) { this.lucro = lucro; }

    @Override
    public String toString() {
        return identificacao + " (" + status + ")";
    }
}
