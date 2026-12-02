package br.edu.soa.restaurante.infraestrutura;

import br.edu.soa.restaurante.aplicacao.Repositorio;
import br.edu.soa.restaurante.dominio.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação da porta Repositorio usando JDBC puro + MySQL.
 * Cada método abre a conexão, executa o SQL e fecha (try-with-resources).
 */
public class JdbcRepositorio implements Repositorio {

    private final String url;
    private final String usuario;
    private final String senha;

    public JdbcRepositorio(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    // ============================== MESAS ==============================

    @Override public List<Mesa> listarMesas() {
        List<Mesa> lista = new ArrayList<>();
        try (Connection c = conectar();
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM mesa ORDER BY numero")) {
            while (rs.next()) lista.add(lerMesa(rs));
        } catch (SQLException e) { throw erro(e); }
        return lista;
    }

    @Override public Optional<Mesa> buscarMesa(long id) {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM mesa WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lerMesa(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw erro(e); }
    }

    @Override public Mesa salvarMesa(Mesa m) {
        if (m.getId() == 0) {
            long id = inserir("INSERT INTO mesa (numero, situacao) VALUES (?, ?)", m.getNumero(), m.getSituacao().name());
            m.setId(id);
        } else {
            executar("UPDATE mesa SET numero = ? WHERE id = ?", m.getNumero(), m.getId());
        }
        return buscarMesa(m.getId()).orElseThrow();
    }

    @Override public void alterarSituacaoMesa(long mesaId, SituacaoMesa situacao) {
        executar("UPDATE mesa SET situacao = ? WHERE id = ?", situacao.name(), mesaId);
    }

    @Override public void excluirMesa(long id) { executar("DELETE FROM mesa WHERE id = ?", id); }

    private Mesa lerMesa(ResultSet rs) throws SQLException {
        return new Mesa(rs.getLong("id"), rs.getInt("numero"), SituacaoMesa.valueOf(rs.getString("situacao")));
    }

    // ============================ CATEGORIAS ===========================

    @Override public List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        try (Connection c = conectar();
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM categoria ORDER BY nome")) {
            while (rs.next()) lista.add(lerCategoria(rs));
        } catch (SQLException e) { throw erro(e); }
        return lista;
    }

    @Override public Optional<Categoria> buscarCategoria(long id) {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM categoria WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lerCategoria(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw erro(e); }
    }

    @Override public Categoria salvarCategoria(Categoria cat) {
        if (cat.getId() == 0) {
            cat.setId(inserir("INSERT INTO categoria (nome, descricao, ativo) VALUES (?, ?, ?)",
                    cat.getNome(), cat.getDescricao(), cat.isAtivo()));
        } else {
            executar("UPDATE categoria SET nome = ?, descricao = ?, ativo = ? WHERE id = ?",
                    cat.getNome(), cat.getDescricao(), cat.isAtivo(), cat.getId());
        }
        return buscarCategoria(cat.getId()).orElseThrow();
    }

    @Override public void excluirCategoria(long id) { executar("DELETE FROM categoria WHERE id = ?", id); }

    private Categoria lerCategoria(ResultSet rs) throws SQLException {
        return new Categoria(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"), rs.getBoolean("ativo"));
    }

    // ============================= PRODUTOS ============================

    private static final String SQL_PRODUTO =
            "SELECT p.*, c.nome AS categoria_nome FROM produto p JOIN categoria c ON c.id = p.categoria_id ";

    @Override public List<Produto> listarProdutos() {
        List<Produto> lista = new ArrayList<>();
        try (Connection c = conectar();
             ResultSet rs = c.createStatement().executeQuery(SQL_PRODUTO + "ORDER BY c.nome, p.nome")) {
            while (rs.next()) lista.add(lerProduto(rs));
        } catch (SQLException e) { throw erro(e); }
        return lista;
    }

    @Override public Optional<Produto> buscarProduto(long id) {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(SQL_PRODUTO + "WHERE p.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(lerProduto(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw erro(e); }
    }

    @Override public Produto salvarProduto(Produto p) {
        if (p.getId() == 0) {
            p.setId(inserir("INSERT INTO produto (categoria_id, nome, descricao, imagem, preco, porcao, disponivel) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    p.getCategoriaId(), p.getNome(), p.getDescricao(), p.getImagem(), p.getPreco(), p.getPorcao(), p.isDisponivel()));
        } else {
            executar("UPDATE produto SET categoria_id = ?, nome = ?, descricao = ?, imagem = ?, preco = ?, porcao = ?, "
                            + "disponivel = ? WHERE id = ?",
                    p.getCategoriaId(), p.getNome(), p.getDescricao(), p.getImagem(), p.getPreco(), p.getPorcao(),
                    p.isDisponivel(), p.getId());
        }
        return buscarProduto(p.getId()).orElseThrow();
    }

    @Override public void excluirProduto(long id) { executar("DELETE FROM produto WHERE id = ?", id); }

    private Produto lerProduto(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getLong("id"));
        p.setCategoriaId(rs.getLong("categoria_id"));
        p.setCategoriaNome(rs.getString("categoria_nome"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setImagem(rs.getString("imagem"));
        p.setPreco(rs.getBigDecimal("preco"));
        p.setPorcao(rs.getString("porcao"));
        p.setDisponivel(rs.getBoolean("disponivel"));
        return p;
    }

    // ============================= PEDIDOS =============================

    private static final String SQL_PEDIDO =
            "SELECT p.*, m.numero AS mesa_numero FROM pedido p JOIN mesa m ON m.id = p.mesa_id ";

    @Override public List<Pedido> listarPedidos() {
        List<Pedido> lista = new ArrayList<>();
        try (Connection c = conectar()) {
            try (ResultSet rs = c.createStatement().executeQuery(SQL_PEDIDO + "ORDER BY p.id DESC")) {
                while (rs.next()) lista.add(lerPedido(rs));
            }
            for (Pedido p : lista) p.setItens(lerItens(c, p.getId()));
        } catch (SQLException e) { throw erro(e); }
        return lista;
    }

    @Override public Optional<Pedido> buscarPedido(long id) {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(SQL_PEDIDO + "WHERE p.id = ?")) {
            ps.setLong(1, id);
            Pedido pedido;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                pedido = lerPedido(rs);
            }
            pedido.setItens(lerItens(c, id));
            return Optional.of(pedido);
        } catch (SQLException e) { throw erro(e); }
    }

    @Override public Pedido inserirPedido(Pedido p) {
        p.setId(inserir("INSERT INTO pedido (mesa_id, data_hora, situacao) VALUES (?, ?, ?)",
                p.getMesaId(), p.getDataHora() + ":00", p.getSituacao().name()));
        return p;
    }

    @Override public void alterarSituacaoPedido(long pedidoId, SituacaoPedido situacao) {
        executar("UPDATE pedido SET situacao = ? WHERE id = ?", situacao.name(), pedidoId);
    }

    @Override public void inserirItem(long pedidoId, ItemPedido i) {
        inserir("INSERT INTO item_pedido (pedido_id, produto_id, nome_produto, quantidade, preco_unitario) "
                        + "VALUES (?, ?, ?, ?, ?)",
                pedidoId, i.getProdutoId(), i.getNomeProduto(), i.getQuantidade(), i.getPrecoUnitario());
    }

    @Override public void excluirItem(long pedidoId, long itemId) {
        executar("DELETE FROM item_pedido WHERE id = ? AND pedido_id = ?", itemId, pedidoId);
    }

    private Pedido lerPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getLong("id"));
        p.setMesaId(rs.getLong("mesa_id"));
        p.setMesaNumero(rs.getInt("mesa_numero"));
        p.setDataHora(rs.getString("data_hora").substring(0, 16)); // "yyyy-MM-dd HH:mm"
        p.setSituacao(SituacaoPedido.valueOf(rs.getString("situacao")));
        return p;
    }

    private List<ItemPedido> lerItens(Connection c, long pedidoId) throws SQLException {
        List<ItemPedido> itens = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM item_pedido WHERE pedido_id = ? ORDER BY id")) {
            ps.setLong(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    itens.add(new ItemPedido(rs.getLong("id"), rs.getLong("produto_id"), rs.getString("nome_produto"),
                            rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario")));
                }
            }
        }
        return itens;
    }

    // ============================ AUXILIARES ===========================

    /** INSERT que devolve o id gerado pelo AUTO_INCREMENT. */
    private long inserir(String sql, Object... parametros) {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, parametros);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) { throw erro(e); }
    }

    /** UPDATE / DELETE. */
    private void executar(String sql, Object... parametros) {
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, parametros);
            ps.executeUpdate();
        } catch (SQLException e) { throw erro(e); }
    }

    private void preencher(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) ps.setObject(i + 1, parametros[i]);
    }

    private RuntimeException erro(SQLException e) {
        return new IllegalStateException("Erro no banco de dados: " + e.getMessage(), e);
    }
}
