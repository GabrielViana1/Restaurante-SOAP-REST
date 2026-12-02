package br.edu.soa.restaurante.dominio;

import java.math.BigDecimal;

/**
 * Item de um pedido. Guarda uma CÓPIA do nome e do preço do produto no
 * momento da venda: se o preço mudar depois, a conta antiga não muda.
 */
public class ItemPedido {
    private long id;
    private long produtoId;
    private String nomeProduto;
    private int quantidade;
    private BigDecimal precoUnitario = BigDecimal.ZERO;

    public ItemPedido() { }

    public ItemPedido(long id, long produtoId, String nomeProduto, int quantidade, BigDecimal precoUnitario) {
        this.id = id;
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    /** Regra de domínio: subtotal = preço unitário x quantidade. */
    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProdutoId() { return produtoId; }
    public void setProdutoId(long produtoId) { this.produtoId = produtoId; }
    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
}
