package br.edu.soa.restaurante.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Conta de uma mesa. */
public class Pedido {
    private long id;
    private long mesaId;
    private int mesaNumero;          // preenchido nas consultas
    private String dataHora;         // texto "yyyy-MM-dd HH:mm" (simples para XML e JSON)
    private SituacaoPedido situacao = SituacaoPedido.ABERTO;
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() { }

    /** Regra de domínio: total = soma dos subtotais. */
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public boolean isAberto() { return situacao == SituacaoPedido.ABERTO; }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getMesaId() { return mesaId; }
    public void setMesaId(long mesaId) { this.mesaId = mesaId; }
    public int getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(int mesaNumero) { this.mesaNumero = mesaNumero; }
    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }
    public SituacaoPedido getSituacao() { return situacao; }
    public void setSituacao(SituacaoPedido situacao) { this.situacao = situacao; }
    public List<ItemPedido> getItens() { return itens; }
    public void setItens(List<ItemPedido> itens) { this.itens = itens; }

    @Override public String toString() { return "Pedido #" + id + " - Mesa " + mesaNumero + " (" + situacao + ")"; }
}
