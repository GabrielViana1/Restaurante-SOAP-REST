package br.edu.soa.restaurante.desktop;

import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.table.DefaultTableModel;

/** Pequenos atalhos reaproveitados pelas telas. */
final class Tabelas {

    private Tabelas() { }

    /** Modelo de tabela somente leitura. */
    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int linha, int coluna) { return false; }
        };
    }

    static JButton botao(String texto, ActionListener acao) {
        JButton b = new JButton(texto);
        b.addActionListener(acao);
        return b;
    }
}
