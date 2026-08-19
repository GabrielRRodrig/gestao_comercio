package com.pastelaria.app.controller;

import com.pastelaria.app.dao.GastoDAO;
import com.pastelaria.app.model.Gasto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class GastoController {

    private final GastoDAO gastoDAO = new GastoDAO();
    private final ObservableList<Gasto> gastos = FXCollections.observableArrayList();

    public ObservableList<Gasto> getGastosObservaveis() {
        return gastos;
    }

    public void carregarPorPeriodo(LocalDate inicio, LocalDate fim) {
        gastos.setAll(gastoDAO.listarPorPeriodo(inicio, fim));
    }

    public void salvar(Gasto gasto) {
        if (gasto.getDescricao() == null || gasto.getDescricao().isBlank())
            throw new IllegalArgumentException("Informe a descrição do gasto.");
        if (gasto.getValor() <= 0)
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        gastoDAO.inserir(gasto);
        carregarPorPeriodo(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    public void excluir(Gasto gasto) {
        gastoDAO.excluir(gasto.getId());
        carregarPorPeriodo(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }
}
