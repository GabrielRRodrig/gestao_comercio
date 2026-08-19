package com.pastelaria.app.controller;

import com.pastelaria.app.dao.GastoDAO;
import com.pastelaria.app.dao.MesaDAO;
import com.pastelaria.app.model.Gasto;
import com.pastelaria.app.model.Mesa;

import java.time.LocalDate;
import java.util.List;

public class DashboardController {

    private final MesaDAO mesaDAO = new MesaDAO();
    private final GastoDAO gastoDAO = new GastoDAO();

    public static class ResumoPeriodo {
        public double totalFaturado;
        public double totalCustoVendas; // CPV - Custo dos Produtos Vendidos
        public double totalGastos;      // despesas/compras registradas
        public double lucroBruto;       // faturado - CPV
        public double fluxoCaixa;       // faturado - gastos
        public int quantidadeMesas;
    }

    public ResumoPeriodo gerarResumo(LocalDate inicio, LocalDate fim) {
        ResumoPeriodo resumo = new ResumoPeriodo();
        List<Mesa> mesas = mesaDAO.listarFechadasPorPeriodo(inicio, fim);
        for (Mesa m : mesas) {
            resumo.totalFaturado += m.getTotalFaturado();
            resumo.totalCustoVendas += m.getTotalCusto();
        }
        resumo.quantidadeMesas = mesas.size();
        resumo.lucroBruto = resumo.totalFaturado - resumo.totalCustoVendas;

        List<Gasto> gastos = gastoDAO.listarPorPeriodo(inicio, fim);
        for (Gasto g : gastos) {
            resumo.totalGastos += g.getValor();
        }
        resumo.fluxoCaixa = resumo.totalFaturado - resumo.totalGastos;
        return resumo;
    }

    public ResumoPeriodo gerarResumoDiario(LocalDate dia) {
        return gerarResumo(dia, dia);
    }

    public ResumoPeriodo gerarResumoSemanal() {
        LocalDate hoje = LocalDate.now();
        return gerarResumo(hoje.minusDays(6), hoje);
    }
}
