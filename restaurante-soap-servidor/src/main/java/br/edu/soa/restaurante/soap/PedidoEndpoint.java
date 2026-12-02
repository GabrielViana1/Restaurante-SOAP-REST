package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.contrato.PedidoService;
import br.edu.soa.restaurante.contrato.Soap;
import br.edu.soa.restaurante.dominio.Pedido;
import jakarta.jws.WebService;
import java.util.List;

@WebService(endpointInterface = "br.edu.soa.restaurante.contrato.PedidoService",
        serviceName = "PedidoService", portName = "PedidoPort", targetNamespace = Soap.NS)
public class PedidoEndpoint implements PedidoService {

    @Override public List<Pedido> listarPedidos() { return Contexto.restaurante().listarPedidos(); }
    @Override public Pedido buscarPedido(long id) { return Contexto.restaurante().buscarPedido(id); }
    @Override public Pedido abrirPedido(long mesaId) { return Contexto.restaurante().abrirPedido(mesaId); }

    @Override public Pedido adicionarItem(long pedidoId, long produtoId, int quantidade) {
        return Contexto.restaurante().adicionarItem(pedidoId, produtoId, quantidade);
    }

    @Override public Pedido removerItem(long pedidoId, long itemId) {
        return Contexto.restaurante().removerItem(pedidoId, itemId);
    }

    @Override public Pedido fecharPedido(long pedidoId) { return Contexto.restaurante().fecharPedido(pedidoId); }
    @Override public Pedido cancelarPedido(long pedidoId) { return Contexto.restaurante().cancelarPedido(pedidoId); }
}
