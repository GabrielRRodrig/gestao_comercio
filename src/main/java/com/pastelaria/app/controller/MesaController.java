package com.pastelaria.app.controller;

import com.pastelaria.app.dao.MesaDAO;
import com.pastelaria.app.model.ItemMesa;
import com.pastelaria.app.model.Mesa;
import com.pastelaria.app.model.Produto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class MesaController {

    private final MesaDAO mesaDAO = new MesaDAO();
    private final ObservableList<Mesa> mesasAbertas = FXCollections.observableArrayList();

    public ObservableList<Mesa> getMesasAbertasObservaveis() {
        return mesasAbertas;
    }

    public void carregarMesasAbertas() {
        mesasAbertas.setAll(mesaDAO.listarAbertas());
    }

    public Mesa abrirMesa(String identificacao) {
        if (identificacao == null || identificacao.isBlank())
            throw new IllegalArgumentException("Informe a identificação da mesa/comanda.");
        Mesa mesa = new Mesa();
        mesa.setIdentificacao(identificacao);
        int id = mesaDAO.abrirMesa(mesa);
        mesa.setId(id);
        carregarMesasAbertas();
        return mesa;
    }

    public void adicionarProdutoNaMesa(Mesa mesa, Produto produto, int quantidade) {
        if (quantidade <= 0)
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        ItemMesa item = new ItemMesa();
        item.setMesaId(mesa.getId());
        item.setProdutoId(produto.getId());
        item.setProdutoNome(produto.getNome());
        item.setQuantidade(quantidade);
        item.setPrecoVendaUnitario(produto.getPrecoVenda());
        item.setCustoUnitario(produto.getCustoTotal());
        mesaDAO.adicionarItem(item);
        recarregarItens(mesa);
    }

    public void removerItem(Mesa mesa, ItemMesa item) {
        mesaDAO.removerItem(item.getId());
        recarregarItens(mesa);
    }

    public void recarregarItens(Mesa mesa) {
        mesa.setItens(mesaDAO.listarItens(mesa.getId()));
        mesa.recalcularTotais();
    }

    /** Fecha a mesa e registra o lucro obtido. */
    public void fecharMesa(Mesa mesa) {
        if (mesa.getItens().isEmpty())
            throw new IllegalArgumentException("Não é possível fechar uma mesa sem itens.");
        mesa.recalcularTotais();
        mesa.setStatus(Mesa.Status.FECHADA);
        mesaDAO.fecharMesa(mesa);
        carregarMesasAbertas();
    }
}
