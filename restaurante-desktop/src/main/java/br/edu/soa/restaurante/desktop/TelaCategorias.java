package br.edu.soa.restaurante.desktop;

import br.edu.soa.restaurante.contrato.CategoriaService;
import br.edu.soa.restaurante.dominio.Categoria;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Cadastro de categorias (administração). */
public class TelaCategorias extends JPanel {

    private final CategoriaService servico = ConexaoSoap.categorias();
    private final DefaultTableModel modelo = Tabelas.modelo("ID", "Nome", "Descrição", "Ativa");
    private final JTable tabela = new JTable(modelo);
    private final JTextField txtNome = new JTextField(12);
    private final JTextField txtDescricao = new JTextField(20);
    private final JCheckBox chkAtivo = new JCheckBox("Ativa", true);
    private List<Categoria> categorias = List.of();
    private long idSelecionado = 0;

    public TelaCategorias() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel();
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("Descrição:"));
        form.add(txtDescricao);
        form.add(chkAtivo);
        form.add(Tabelas.botao("Novo", e -> limpar()));
        form.add(Tabelas.botao("Salvar", e -> salvar()));
        form.add(Tabelas.botao("Excluir", e -> excluir()));

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> selecionar());
        carregar();
    }

    private void carregar() {
        try {
            categorias = servico.listarCategorias();
            modelo.setRowCount(0);
            for (Categoria c : categorias)
                modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getDescricao(), c.isAtivo() ? "Sim" : "Não"});
            limpar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Categoria c = categorias.get(linha);
        idSelecionado = c.getId();
        txtNome.setText(c.getNome());
        txtDescricao.setText(c.getDescricao());
        chkAtivo.setSelected(c.isAtivo());
    }

    private void salvar() {
        try {
            servico.salvarCategoria(new Categoria(idSelecionado, txtNome.getText().trim(),
                    txtDescricao.getText().trim(), chkAtivo.isSelected()));
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void excluir() {
        if (idSelecionado == 0) return;
        try {
            servico.excluirCategoria(idSelecionado);
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void limpar() {
        idSelecionado = 0;
        txtNome.setText("");
        txtDescricao.setText("");
        chkAtivo.setSelected(true);
        tabela.clearSelection();
    }
}
