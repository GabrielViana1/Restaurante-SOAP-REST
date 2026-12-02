package br.edu.soa.restaurante.desktop;

import br.edu.soa.restaurante.contrato.MesaService;
import br.edu.soa.restaurante.dominio.Mesa;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Cadastro de mesas (administração). */
public class TelaMesas extends JPanel {

    private final MesaService servico = ConexaoSoap.mesas();
    private final DefaultTableModel modelo = Tabelas.modelo("ID", "Número", "Situação");
    private final JTable tabela = new JTable(modelo);
    private final JTextField txtNumero = new JTextField(6);
    private List<Mesa> mesas = List.of();
    private long idSelecionado = 0;

    public TelaMesas() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel();
        form.add(new JLabel("Número:"));
        form.add(txtNumero);
        form.add(Tabelas.botao("Novo", e -> limpar()));
        form.add(Tabelas.botao("Salvar", e -> salvar()));
        form.add(Tabelas.botao("Excluir", e -> excluir()));
        form.add(Tabelas.botao("Atualizar", e -> carregar()));

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> selecionar());
        carregar();
    }

    private void carregar() {
        try {
            mesas = servico.listarMesas();
            modelo.setRowCount(0);
            for (Mesa m : mesas) modelo.addRow(new Object[]{m.getId(), m.getNumero(), m.getSituacao()});
            limpar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) return;
        Mesa m = mesas.get(linha);
        idSelecionado = m.getId();
        txtNumero.setText(String.valueOf(m.getNumero()));
    }

    private void salvar() {
        try {
            Mesa m = new Mesa();
            m.setId(idSelecionado);
            m.setNumero(Integer.parseInt(txtNumero.getText().trim()));
            servico.salvarMesa(m);
            carregar();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite um número válido.");
        } catch (Exception e) { App.erro(this, e); }
    }

    private void excluir() {
        if (idSelecionado == 0) return;
        try {
            servico.excluirMesa(idSelecionado);
            carregar();
        } catch (Exception e) { App.erro(this, e); }
    }

    private void limpar() {
        idSelecionado = 0;
        txtNumero.setText("");
        tabela.clearSelection();
    }
}
