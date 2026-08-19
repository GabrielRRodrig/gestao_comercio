package com.pastelaria.app.controller;

import com.pastelaria.app.dao.ProdutoDAO;
import com.pastelaria.app.model.Produto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class ProdutoController {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();

    public ObservableList<Produto> getProdutosObservaveis() {
        return produtos;
    }

    public void carregarTodos() {
        List<Produto> lista = produtoDAO.listarTodos();
        produtos.setAll(lista);
    }

    public void salvar(Produto produto) {
        validar(produto);
        if (produto.getId() == 0) {
            int id = produtoDAO.inserir(produto);
            produto.setId(id);
        } else {
            produtoDAO.atualizar(produto);
        }
        carregarTodos();
    }

    public void excluir(Produto produto) {
        produtoDAO.excluir(produto.getId());
        carregarTodos();
    }

    private void validar(Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank())
            throw new IllegalArgumentException("Informe o nome do produto.");
        if (produto.getMargemPercentual() < 0)
            throw new IllegalArgumentException("A margem não pode ser negativa.");
        if (produto.getPrecoVenda() < 0)
            throw new IllegalArgumentException("O preço de venda não pode ser negativo.");
        if (produto.getFichaTecnica().isEmpty())
            throw new IllegalArgumentException("Adicione ao menos um insumo à ficha técnica.");
    }
}
