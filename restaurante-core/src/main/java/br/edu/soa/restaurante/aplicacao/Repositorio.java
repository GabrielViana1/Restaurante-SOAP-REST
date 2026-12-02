package br.edu.soa.restaurante.aplicacao;

import br.edu.soa.restaurante.dominio.*;
import java.util.List;
import java.util.Optional;

/**
 * "Porta" de persistência (Clean Architecture): a aplicação só conhece
 * esta interface. Quem implementa é a infraestrutura (JdbcRepositorio).
 */
public interface Repositorio {

    // Mesas
    List<Mesa> listarMesas();
    Optional<Mesa> buscarMesa(long id);
    Mesa salvarMesa(Mesa mesa);                 // id == 0 -> insere; senão atualiza
    void alterarSituacaoMesa(long mesaId, SituacaoMesa situacao);
    void excluirMesa(long id);

    // Categorias
    List<Categoria> listarCategorias();
    Optional<Categoria> buscarCategoria(long id);
    Categoria salvarCategoria(Categoria categoria);
    void excluirCategoria(long id);

    // Produtos
    List<Produto> listarProdutos();
    Optional<Produto> buscarProduto(long id);
    Produto salvarProduto(Produto produto);
    void excluirProduto(long id);

    // Pedidos
    List<Pedido> listarPedidos();
    Optional<Pedido> buscarPedido(long id);
    Pedido inserirPedido(Pedido pedido);
    void alterarSituacaoPedido(long pedidoId, SituacaoPedido situacao);
    void inserirItem(long pedidoId, ItemPedido item);
    void excluirItem(long pedidoId, long itemId);
}
