package br.edu.soa.restaurante.aplicacao;

import static org.junit.jupiter.api.Assertions.*;

import br.edu.soa.restaurante.dominio.*;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Testa as regras de negócio SEM banco, usando um repositório em memória. */
class RestauranteTest {

    private Restaurante restaurante;
    private long mesaId;
    private long produtoId;

    @BeforeEach
    void preparar() {
        restaurante = new Restaurante(new RepositorioEmMemoria());
        mesaId = restaurante.salvarMesa(new Mesa(0, 1, SituacaoMesa.LIVRE)).getId();
        long categoriaId = restaurante.salvarCategoria(new Categoria(0, "Massas", "", true)).getId();
        Produto p = new Produto();
        p.setCategoriaId(categoriaId);
        p.setNome("Lasanha");
        p.setPreco(new BigDecimal("40.00"));
        produtoId = restaurante.salvarProduto(p).getId();
    }

    @Test
    void abrirPedidoOcupaAMesa() {
        restaurante.abrirPedido(mesaId);
        assertEquals(SituacaoMesa.OCUPADA, restaurante.buscarMesa(mesaId).getSituacao());
    }

    @Test
    void naoAbreDoisPedidosNaMesmaMesa() {
        restaurante.abrirPedido(mesaId);
        assertThrows(RegraException.class, () -> restaurante.abrirPedido(mesaId));
    }

    @Test
    void calculaTotalEFechaLiberandoAMesa() {
        Pedido pedido = restaurante.abrirPedido(mesaId);
        pedido = restaurante.adicionarItem(pedido.getId(), produtoId, 2);
        assertEquals(new BigDecimal("80.00"), pedido.getTotal());

        pedido = restaurante.fecharPedido(pedido.getId());
        assertEquals(SituacaoPedido.FECHADO, pedido.getSituacao());
        assertEquals(SituacaoMesa.LIVRE, restaurante.buscarMesa(mesaId).getSituacao());
    }

    @Test
    void naoFechaPedidoVazio() {
        Pedido pedido = restaurante.abrirPedido(mesaId);
        assertThrows(RegraException.class, () -> restaurante.fecharPedido(pedido.getId()));
    }

    @Test
    void precoDoItemNaoMudaSeOProdutoMudar() {
        Pedido pedido = restaurante.abrirPedido(mesaId);
        restaurante.adicionarItem(pedido.getId(), produtoId, 1);
        Produto produto = restaurante.buscarProduto(produtoId);
        produto.setPreco(new BigDecimal("99.00"));
        restaurante.salvarProduto(produto);
        assertEquals(new BigDecimal("40.00"), restaurante.buscarPedido(pedido.getId()).getTotal());
    }

    @Test
    void pedidoFechadoNaoAceitaItens() {
        Pedido pedido = restaurante.abrirPedido(mesaId);
        restaurante.cancelarPedido(pedido.getId());
        assertThrows(RegraException.class, () -> restaurante.adicionarItem(pedido.getId(), produtoId, 1));
    }

    // ------------------------------------------------------------------
    /** Implementação "falsa" da porta Repositorio, guardando tudo em Maps. */
    static class RepositorioEmMemoria implements Repositorio {
        private long seq = 1;
        private final Map<Long, Mesa> mesas = new LinkedHashMap<>();
        private final Map<Long, Categoria> categorias = new LinkedHashMap<>();
        private final Map<Long, Produto> produtos = new LinkedHashMap<>();
        private final Map<Long, Pedido> pedidos = new LinkedHashMap<>();

        public List<Mesa> listarMesas() { return new ArrayList<>(mesas.values()); }
        public Optional<Mesa> buscarMesa(long id) { return Optional.ofNullable(mesas.get(id)); }
        public Mesa salvarMesa(Mesa m) { if (m.getId() == 0) m.setId(seq++); mesas.put(m.getId(), m); return m; }
        public void alterarSituacaoMesa(long id, SituacaoMesa s) { mesas.get(id).setSituacao(s); }
        public void excluirMesa(long id) { mesas.remove(id); }

        public List<Categoria> listarCategorias() { return new ArrayList<>(categorias.values()); }
        public Optional<Categoria> buscarCategoria(long id) { return Optional.ofNullable(categorias.get(id)); }
        public Categoria salvarCategoria(Categoria c) { if (c.getId() == 0) c.setId(seq++); categorias.put(c.getId(), c); return c; }
        public void excluirCategoria(long id) { categorias.remove(id); }

        public List<Produto> listarProdutos() { return new ArrayList<>(produtos.values()); }
        public Optional<Produto> buscarProduto(long id) { return Optional.ofNullable(produtos.get(id)); }
        public Produto salvarProduto(Produto p) { if (p.getId() == 0) p.setId(seq++); produtos.put(p.getId(), p); return p; }
        public void excluirProduto(long id) { produtos.remove(id); }

        public List<Pedido> listarPedidos() { return new ArrayList<>(pedidos.values()); }
        public Optional<Pedido> buscarPedido(long id) { return Optional.ofNullable(pedidos.get(id)); }
        public Pedido inserirPedido(Pedido p) { p.setId(seq++); pedidos.put(p.getId(), p); return p; }
        public void alterarSituacaoPedido(long id, SituacaoPedido s) { pedidos.get(id).setSituacao(s); }
        public void inserirItem(long pedidoId, ItemPedido i) { i.setId(seq++); pedidos.get(pedidoId).getItens().add(i); }
        public void excluirItem(long pedidoId, long itemId) { pedidos.get(pedidoId).getItens().removeIf(i -> i.getId() == itemId); }
    }
}
