package br.edu.soa.restaurante.contrato;

import br.edu.soa.restaurante.dominio.Pedido;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(name = "PedidoService", targetNamespace = Soap.NS)
public interface PedidoService {

    @WebMethod List<Pedido> listarPedidos();

    @WebMethod Pedido buscarPedido(@WebParam(name = "id") long id);

    @WebMethod Pedido abrirPedido(@WebParam(name = "mesaId") long mesaId);

    @WebMethod Pedido adicionarItem(@WebParam(name = "pedidoId") long pedidoId,
                                    @WebParam(name = "produtoId") long produtoId,
                                    @WebParam(name = "quantidade") int quantidade);

    @WebMethod Pedido removerItem(@WebParam(name = "pedidoId") long pedidoId,
                                  @WebParam(name = "itemId") long itemId);

    @WebMethod Pedido fecharPedido(@WebParam(name = "pedidoId") long pedidoId);

    @WebMethod Pedido cancelarPedido(@WebParam(name = "pedidoId") long pedidoId);
}
