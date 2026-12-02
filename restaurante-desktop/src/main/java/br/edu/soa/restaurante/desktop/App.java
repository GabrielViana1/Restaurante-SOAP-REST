package br.edu.soa.restaurante.desktop;

import javax.swing.*;

/** Janela principal: uma aba para cada tela. Rode esta classe (Run As > Java Application). */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                JTabbedPane abas = new JTabbedPane();
                abas.addTab("Garçom (Pedidos)", new TelaPedidos());
                abas.addTab("Mesas", new TelaMesas());
                abas.addTab("Categorias", new TelaCategorias());
                abas.addTab("Produtos", new TelaProdutos());

                JFrame janela = new JFrame("Restaurante SOA - Desktop (SOAP)");
                janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                janela.setContentPane(abas);
                janela.setSize(900, 560);
                janela.setLocationRelativeTo(null);
                janela.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao servidor SOAP.\n"
                        + "Confira se o Tomcat está rodando em http://localhost:8080/restaurante\n\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /** Mostra a mensagem de erro que veio do servidor (ex.: "A mesa 1 já está ocupada."). */
    static void erro(java.awt.Component tela, Exception e) {
        JOptionPane.showMessageDialog(tela, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
