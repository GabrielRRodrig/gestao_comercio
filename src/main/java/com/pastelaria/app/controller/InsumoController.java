package com.pastelaria.app.controller;

import com.pastelaria.app.dao.InsumoDAO;
import com.pastelaria.app.model.Insumo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class InsumoController {

    private final InsumoDAO insumoDAO = new InsumoDAO();
    private final ObservableList<Insumo> insumos = FXCollections.observableArrayList();

    public ObservableList<Insumo> getInsumosObservaveis() {
        return insumos;
    }

    public void carregarTodos() {
        List<Insumo> lista = insumoDAO.listarTodos();
        insumos.setAll(lista);
    }

    public void salvar(Insumo insumo) {
        validar(insumo);
        if (insumo.getId() == 0) {
            int id = insumoDAO.inserir(insumo);
            insumo.setId(id);
        } else {
            insumoDAO.atualizar(insumo);
        }
        carregarTodos();
    }

    public void atualizarPreco(Insumo insumo, double novoPreco) {
        if (novoPreco < 0) throw new IllegalArgumentException("O preço não pode ser negativo.");
        insumoDAO.atualizarPreco(insumo.getId(), novoPreco);
        carregarTodos();
    }

    public void excluir(Insumo insumo) {
        insumoDAO.excluir(insumo.getId());
        carregarTodos();
    }

    private void validar(Insumo insumo) {
        if (insumo.getNome() == null || insumo.getNome().isBlank())
            throw new IllegalArgumentException("Informe o nome do insumo.");
        if (insumo.getPrecoCompra() < 0)
            throw new IllegalArgumentException("O preço de compra não pode ser negativo.");
        if (insumo.getQuantidadeComprada() <= 0)
            throw new IllegalArgumentException("A quantidade comprada deve ser maior que zero.");
        if (insumo.getRendimentoPercentual() <= 0 || insumo.getRendimentoPercentual() > 100)
            throw new IllegalArgumentException("O rendimento deve estar entre 0 e 100%.");
        if (insumo.getTamanhoPorcao() <= 0)
            throw new IllegalArgumentException("O tamanho da porção deve ser maior que zero.");
    }
}
