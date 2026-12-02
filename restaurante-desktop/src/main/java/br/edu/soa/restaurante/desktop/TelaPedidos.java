package br.edu.soa.restaurante.desktop;

import br.edu.soa.restaurante.contrato.MesaService;
import br.edu.soa.restaurante.contrato.PedidoService;
import br.edu.soa.restaurante.contrato.ProdutoService;
import br.edu.soa.restaurante.dominio.*;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Tela do garçom: escolhe a mesa, abre o pedido, lança itens, fecha ou cancela.
 * O total e a situação SEMPRE vêm do servidor (a regra está lá, não aqui).
 */
public class TelaPedidos extends JPanel {

    private final MesaService mesaServico = ConexaoSoap.mesas();
    private final ProdutoService produtoServico = ConexaoSoap.produtos();
    private final PedidoService pedidoServico = ConexaoSoap.pedidos();

    private final JComboBox<Mesa> cbMesa = new JComboBox<>();
    private final JComboBox<Produto> cbProduto = new JComboBox<>();
    private final JSpinner spQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final DefaultTableModel modelo = Tabelas.modelo("Item", "Produto", "Qtd", "Preço unit.", "Subtotal");
    private final JTable tabela = new JTable(modelo);
    private final JLabel lblPedido = new JLabel("Nenhum pedido selecionado");
    private final JLabel lblTotal = new JLabel("Total: R$ 0,00");
    private final JButton btAbrir = Tabelas.botao("Abrir pedido", e -> abrirPedido());
    private final JButton btAdicionar = Tabelas.botao("Adicionar item", e -> adicionarItem());
    private final JButton btRemover = Tabelas.botao("Remover item", e -> removerItem());
    private final JButton btFechar = Tabelas.botao("Fechar conta", e -> fechar());
    private final JButton btCancelar = Tabelas.botao("Cancelar pedido", e -> cancelar());

    private Pedido pedido;          // pedido mostrado na tela
    private boolean carregando;     // evita eventos do combo durante a recarga

    public TelaPedidos() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel linha1 = new JPanel();
        linha1.add(new JLabel("Mesa:"));
        linha1.add(cbMesa);
        linha1.add(btAbrir);
        linha1.add(Tabelas.botao("Atualizar", e -> carregar()));

        JPanel linha2 = new JPanel();
        linha2.add(new JLabel("Produto:"));
        linha2.add(cbProduto);
        linha2.add(new JLabel("Qtd:"));
        linha2.add(spQuantidade);
        linha2.add(btAdicionar);
        linha2.add(btRemover);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(linha1, BorderLayout.NORTH);
        topo.add(linha2, BorderLayout.SOUTH);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(lblPedido, BorderLayout.WEST);
        JPanel acoes = new JPanel();
        acoes.add(lblTotal);
        acoes.add(btFechar);
        acoes.add(btCancelar);
        rodape.add(acoes, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        cbMesa.addActionListener(e -> mesaEscolhida());
        carregar();
    }

    /** Busca mesas e produtos no servidor. */
    private void carregar() {
        carregando = true;
        try {
            Mesa mesaAtual = (Mesa) cbMesa.getSelectedItem();
            cbMesa.removeAllItems();
            for (Mesa m : mesaServico.listarMesas()) cbMesa.addItem(m);
            if (mesaAtual != null)
                for (int i = 0; i < cbMesa.getItemCount(); i++)
                    if (cbMesa.getItemAt(i).getId() == mesaAtual.getId()) cbMesa.setSelectedIndex(i);

            cbProduto.removeAllItems();
            for (Produto p : produtoServico.listarProdutos())
                if (p.isDisponivel()) cbProduto.addItem(p);
        } catch (Exception e) {
            App.erro(this, e);
        } finally {
            carregando = false;
        }
        mesaEscolhida();
    }

    /** Ao escolher uma mesa ocupada, mostra o pedido aberto dela. */
    private void mesaEscolhida() {
        if (carregando) return;
        Mesa mesa = (Mesa) cbMesa.getSelectedItem();
        Pedido aberto = null;
        if (mesa != null && mesa.getSituacao() == SituacaoMesa.OCUPADA) {
            try {
                for (Pedido p : pedidoServico.listarPedidos())
                    if (p.getMesaId() == mesa.getId() && p.getSituacao() == SituacaoPedido.ABERTO) aberto = p;
            } catch (Exception e) { App.erro(this, e); }
        }
        exibir(aberto);
    }

    private void abrirPedido() {
        Mesa mesa = (Mesa) cbMesa.getSelectedItem();
        if (mesa == null) return;
        try {
            Pedido novo = pedidoServico.abrirPedido(mesa.getId());
            carregar();          // recarrega as mesas (agora ocupada)
            exibir(novo);
        } catch (Exception e) { App.erro(this, e); }
    }

    private void adicionarItem() {
        Produto produto = (Produto) cbProduto.getSelectedItem();
        if (pedido == null || produto == null) return;
        try {
            exibir(pedidoServico.adicionarItem(pedido.getId(), produto.getId(), (Integer) spQuantidade.getValue()));
        } catch (Exception e) { App.erro(this, e); }
    }

    private void removerItem() {
        int linha = tabela.getSelectedRow();
        if (pedido == null || linha < 0) return;
        try {
            long itemId = pedido.getItens().get(linha).getId();
            exibir(pedidoServico.removerItem(pedido.getId(), itemId));
        } catch (Exception e) { App.erro(this, e); }
    }

    private void fechar() {
        if (pedido == null) return;
        if (JOptionPane.showConfirmDialog(this, "Fechar a conta da mesa " + pedido.getMesaNumero() + "?") != 0) return;
        try {
            Pedido fechado = pedidoServico.fecharPedido(pedido.getId());
            JOptionPane.showMessageDialog(this, "Conta fechada. Total: " + moeda(fechado));
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void cancelar() {
        if (pedido == null) return;
        if (JOptionPane.showConfirmDialog(this, "Cancelar o pedido #" + pedido.getId() + "?") != 0) return;
        try {
            pedidoServico.cancelarPedido(pedido.getId());
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    /** Atualiza a tabela, o total e quais botões ficam ativos. */
    private void exibir(Pedido p) {
        pedido = p;
        modelo.setRowCount(0);
        boolean aberto = p != null && p.getSituacao() == SituacaoPedido.ABERTO;
        if (p != null) {
            for (ItemPedido i : p.getItens())
                modelo.addRow(new Object[]{i.getId(), i.getNomeProduto(), i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal()});
            lblPedido.setText("Pedido #" + p.getId() + " · Mesa " + p.getMesaNumero() + " · " + p.getSituacao()
                    + " · aberto em " + p.getDataHora());
        } else {
            lblPedido.setText("Mesa livre — clique em \"Abrir pedido\"");
        }
        lblTotal.setText("Total: " + moeda(p));
        btAbrir.setEnabled(!aberto);
        btAdicionar.setEnabled(aberto);
        btRemover.setEnabled(aberto);
        btFechar.setEnabled(aberto);
        btCancelar.setEnabled(aberto);
    }

    private static String moeda(Pedido p) {
        return p == null ? "R$ 0,00" : String.format("R$ %,.2f", p.getTotal());
    }
}
