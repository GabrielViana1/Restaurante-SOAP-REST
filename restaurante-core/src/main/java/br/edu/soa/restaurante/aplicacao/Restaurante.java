package br.edu.soa.restaurante.aplicacao;

import br.edu.soa.restaurante.dominio.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Casos de uso do restaurante. TODAS as regras de negócio ficam aqui,
 * por isso o SOAP e o REST se comportam igual: os dois chamam esta classe.
 */
public class Restaurante {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Repositorio repositorio;

    public Restaurante(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    // ============================== MESAS ==============================

    public List<Mesa> listarMesas() { return repositorio.listarMesas(); }

    public Mesa buscarMesa(long id) {
        return repositorio.buscarMesa(id)
                .orElseThrow(() -> new NaoEncontradoException("Mesa " + id + " não encontrada."));
    }

    public Mesa salvarMesa(Mesa mesa) {
        if (mesa.getNumero() < 1 || mesa.getNumero() > 9999)
            throw new RegraException("O número da mesa deve ficar entre 1 e 9999.");
        if (mesa.getId() > 0 && buscarMesa(mesa.getId()).getSituacao() == SituacaoMesa.OCUPADA)
            throw new RegraException("Não é possível alterar uma mesa ocupada.");
        for (Mesa outra : repositorio.listarMesas())
            if (outra.getNumero() == mesa.getNumero() && outra.getId() != mesa.getId())
                throw new RegraException("Já existe a mesa " + mesa.getNumero() + ".");
        if (mesa.getId() == 0) mesa.setSituacao(SituacaoMesa.LIVRE);
        return repositorio.salvarMesa(mesa);
    }

    public void excluirMesa(long id) {
        if (buscarMesa(id).getSituacao() == SituacaoMesa.OCUPADA)
            throw new RegraException("Mesa ocupada não pode ser excluída.");
        for (Pedido p : repositorio.listarPedidos())
            if (p.getMesaId() == id)
                throw new RegraException("A mesa tem histórico de pedidos e não pode ser excluída.");
        repositorio.excluirMesa(id);
    }

    // ============================ CATEGORIAS ===========================

    public List<Categoria> listarCategorias() { return repositorio.listarCategorias(); }

    public Categoria buscarCategoria(long id) {
        return repositorio.buscarCategoria(id)
                .orElseThrow(() -> new NaoEncontradoException("Categoria " + id + " não encontrada."));
    }

    public Categoria salvarCategoria(Categoria categoria) {
        if (vazio(categoria.getNome())) throw new RegraException("Informe o nome da categoria.");
        if (categoria.getDescricao() == null) categoria.setDescricao("");
        if (categoria.getId() > 0) buscarCategoria(categoria.getId()); // confere se existe
        return repositorio.salvarCategoria(categoria);
    }

    public void excluirCategoria(long id) {
        buscarCategoria(id);
        for (Produto p : repositorio.listarProdutos())
            if (p.getCategoriaId() == id)
                throw new RegraException("A categoria possui produtos. Exclua ou mova os produtos antes.");
        repositorio.excluirCategoria(id);
    }

    // ============================= PRODUTOS ============================

    public List<Produto> listarProdutos() { return repositorio.listarProdutos(); }

    public Produto buscarProduto(long id) {
        return repositorio.buscarProduto(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto " + id + " não encontrado."));
    }

    public Produto salvarProduto(Produto produto) {
        if (vazio(produto.getNome())) throw new RegraException("Informe o nome do produto.");
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) < 0)
            throw new RegraException("O preço não pode ser negativo.");
        buscarCategoria(produto.getCategoriaId()); // a categoria precisa existir
        if (produto.getId() > 0) buscarProduto(produto.getId());
        if (produto.getDescricao() == null) produto.setDescricao("");
        if (produto.getImagem() == null) produto.setImagem("");
        if (produto.getPorcao() == null) produto.setPorcao("");
        return repositorio.salvarProduto(produto);
    }

    public void excluirProduto(long id) {
        buscarProduto(id);
        for (Pedido p : repositorio.listarPedidos())
            for (ItemPedido i : p.getItens())
                if (i.getProdutoId() == id)
                    throw new RegraException("Produto já foi vendido. Marque como indisponível em vez de excluir.");
        repositorio.excluirProduto(id);
    }

    /** Cardápio público: só produtos disponíveis de categorias ativas. */
    public List<Produto> cardapio() {
        List<Produto> lista = new ArrayList<>();
        for (Produto p : repositorio.listarProdutos()) {
            boolean categoriaAtiva = repositorio.buscarCategoria(p.getCategoriaId())
                    .map(Categoria::isAtivo).orElse(false);
            if (p.isDisponivel() && categoriaAtiva) lista.add(p);
        }
        return lista;
    }

    // ============================= PEDIDOS =============================

    public List<Pedido> listarPedidos() { return repositorio.listarPedidos(); }

    public Pedido buscarPedido(long id) {
        return repositorio.buscarPedido(id)
                .orElseThrow(() -> new NaoEncontradoException("Pedido " + id + " não encontrado."));
    }

    /** Regra: só abre pedido em mesa LIVRE; ao abrir, a mesa fica OCUPADA. */
    public Pedido abrirPedido(long mesaId) {
        Mesa mesa = buscarMesa(mesaId);
        if (mesa.getSituacao() == SituacaoMesa.OCUPADA)
            throw new RegraException("A mesa " + mesa.getNumero() + " já está ocupada.");
        Pedido pedido = new Pedido();
        pedido.setMesaId(mesaId);
        pedido.setDataHora(LocalDateTime.now().format(FORMATO));
        pedido.setSituacao(SituacaoPedido.ABERTO);
        Pedido criado = repositorio.inserirPedido(pedido);
        repositorio.alterarSituacaoMesa(mesaId, SituacaoMesa.OCUPADA);
        return buscarPedido(criado.getId());
    }

    /** Regra: só em pedido ABERTO, produto disponível e quantidade >= 1. Copia nome e preço. */
    public Pedido adicionarItem(long pedidoId, long produtoId, int quantidade) {
        if (quantidade < 1 || quantidade > 100) throw new RegraException("Quantidade deve ficar entre 1 e 100.");
        Pedido pedido = pedidoAberto(pedidoId);
        Produto produto = buscarProduto(produtoId);
        if (!produto.isDisponivel()) throw new RegraException("Produto indisponível no momento.");
        ItemPedido item = new ItemPedido(0, produto.getId(), produto.getNome(), quantidade, produto.getPreco());
        repositorio.inserirItem(pedido.getId(), item);
        return buscarPedido(pedidoId);
    }

    public Pedido removerItem(long pedidoId, long itemId) {
        Pedido pedido = pedidoAberto(pedidoId);
        boolean existe = pedido.getItens().stream().anyMatch(i -> i.getId() == itemId);
        if (!existe) throw new NaoEncontradoException("Item " + itemId + " não pertence ao pedido.");
        repositorio.excluirItem(pedidoId, itemId);
        return buscarPedido(pedidoId);
    }

    /** Regra: só fecha pedido com itens; libera a mesa. */
    public Pedido fecharPedido(long pedidoId) {
        Pedido pedido = pedidoAberto(pedidoId);
        if (pedido.getItens().isEmpty()) throw new RegraException("Não é possível fechar um pedido sem itens.");
        return encerrar(pedido, SituacaoPedido.FECHADO);
    }

    /** Cancelar pode ser com ou sem itens; também libera a mesa. */
    public Pedido cancelarPedido(long pedidoId) {
        return encerrar(pedidoAberto(pedidoId), SituacaoPedido.CANCELADO);
    }

    // ============================ AUXILIARES ===========================

    private Pedido encerrar(Pedido pedido, SituacaoPedido novaSituacao) {
        repositorio.alterarSituacaoPedido(pedido.getId(), novaSituacao);
        repositorio.alterarSituacaoMesa(pedido.getMesaId(), SituacaoMesa.LIVRE);
        return buscarPedido(pedido.getId());
    }

    private Pedido pedidoAberto(long pedidoId) {
        Pedido pedido = buscarPedido(pedidoId);
        if (!pedido.isAberto())
            throw new RegraException("O pedido " + pedidoId + " está " + pedido.getSituacao() + " e não pode ser alterado.");
        return pedido;
    }

    private static boolean vazio(String s) { return s == null || s.isBlank(); }
}
