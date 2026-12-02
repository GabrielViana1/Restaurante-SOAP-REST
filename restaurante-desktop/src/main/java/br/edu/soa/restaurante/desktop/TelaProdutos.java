package br.edu.soa.restaurante.desktop;

import br.edu.soa.restaurante.contrato.CategoriaService;
import br.edu.soa.restaurante.contrato.ProdutoService;
import br.edu.soa.restaurante.dominio.Categoria;
import br.edu.soa.restaurante.dominio.Produto;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Cadastro de produtos (administração). */
public class TelaProdutos extends JPanel {

    private final ProdutoService servico = ConexaoSoap.produtos();
    private final CategoriaService categoriaServico = ConexaoSoap.categorias();

    private final DefaultTableModel modelo = Tabelas.modelo("ID", "Nome", "Categoria", "Preço", "Porção", "Disponível");
    private final JTable tabela = new JTable(modelo);
    private final JTextField txtNome = new JTextField();
    private final JTextField txtDescricao = new JTextField();
    private final JTextField txtImagem = new JTextField();
    private final JTextField txtPreco = new JTextField();
    private final JTextField txtPorcao = new JTextField();
    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();
    private final JCheckBox chkDisponivel = new JCheckBox("Disponível", true);
    private List<Produto> produtos = List.of();
    private long idSelecionado = 0;

    public TelaProdutos() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel campos = new JPanel(new GridLayout(0, 4, 6, 6));
        campos.add(new JLabel("Nome:"));          campos.add(txtNome);
        campos.add(new JLabel("Categoria:"));     campos.add(cbCategoria);
        campos.add(new JLabel("Descrição:"));     campos.add(txtDescricao);
        campos.add(new JLabel("Preço (ex 12.50):")); campos.add(txtPreco);
        campos.add(new JLabel("URL da imagem:")); campos.add(txtImagem);
        campos.add(new JLabel("Porção:"));        campos.add(txtPorcao);
        campos.add(chkDisponivel);                campos.add(new JLabel());

        JPanel botoes = new JPanel();
        botoes.add(Tabelas.botao("Novo", e -> limpar()));
        botoes.add(Tabelas.botao("Salvar", e -> salvar()));
        botoes.add(Tabelas.botao("Excluir", e -> excluir()));
        botoes.add(Tabelas.botao("Atualizar", e -> carregar()));

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(campos, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> selecionar());
        carregar();
    }

    private void carregar() {
        try {
            cbCategoria.removeAllItems();
            for (Categoria c : categoriaServico.listarCategorias()) cbCategoria.addItem(c);

            produtos = servico.listarProdutos();
            modelo.setRowCount(0);
            for (Produto p : produtos)
                modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getCategoriaNome(), p.getPreco(),
                        p.getPorcao(), p.isDisponivel() ? "Sim" : "Não"});
            limpar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Produto p = produtos.get(linha);
        idSelecionado = p.getId();
        txtNome.setText(p.getNome());
        txtDescricao.setText(p.getDescricao());
        txtImagem.setText(p.getImagem());
        txtPreco.setText(p.getPreco().toPlainString());
        txtPorcao.setText(p.getPorcao());
        chkDisponivel.setSelected(p.isDisponivel());
        for (int i = 0; i < cbCategoria.getItemCount(); i++)
            if (cbCategoria.getItemAt(i).getId() == p.getCategoriaId()) cbCategoria.setSelectedIndex(i);
    }

    private void salvar() {
        Categoria categoria = (Categoria) cbCategoria.getSelectedItem();
        if (categoria == null) {
            JOptionPane.showMessageDialog(this, "Cadastre uma categoria primeiro.");
            return;
        }
        try {
            Produto p = new Produto();
            p.setId(idSelecionado);
            p.setCategoriaId(categoria.getId());
            p.setNome(txtNome.getText().trim());
            p.setDescricao(txtDescricao.getText().trim());
            p.setImagem(txtImagem.getText().trim());
            p.setPreco(new BigDecimal(txtPreco.getText().trim().replace(',', '.')));
            p.setPorcao(txtPorcao.getText().trim());
            p.setDisponivel(chkDisponivel.isSelected());
            servico.salvarProduto(p);
            carregar();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço inválido. Use por exemplo 12.50");
        } catch (Exception e) { App.erro(this, e); }
    }

    private void excluir() {
        if (idSelecionado == 0) return;
        try {
            servico.excluirProduto(idSelecionado);
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void limpar() {
        idSelecionado = 0;
        for (JTextField t : new JTextField[]{txtNome, txtDescricao, txtImagem, txtPreco, txtPorcao}) t.setText("");
        chkDisponivel.setSelected(true);
        tabela.clearSelection();
    }
}
