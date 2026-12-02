package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.dominio.Pedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Ciclo da conta: abrir, lançar itens, fechar ou cancelar")
public class PedidoController {

    /** Corpo para abrir pedido: {"mesaId": 1} */
    public record AbrirPedido(long mesaId) { }

    /** Corpo para adicionar item: {"produtoId": 3, "quantidade": 2} */
    public record NovoItem(long produtoId, int quantidade) { }

    private final Restaurante restaurante;

    public PedidoController(Restaurante restaurante) { this.restaurante = restaurante; }

    @GetMapping
    @Operation(summary = "Lista os pedidos (mais recentes primeiro)")
    public List<Pedido> listar() { return restaurante.listarPedidos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um pedido com itens e total")
    public Pedido buscar(@PathVariable long id) { return restaurante.buscarPedido(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abre um pedido para uma mesa livre")
    public Pedido abrir(@RequestBody AbrirPedido corpo) { return restaurante.abrirPedido(corpo.mesaId()); }

    @PostMapping("/{id}/itens")
    @Operation(summary = "Adiciona um item (nome e preço vêm do cadastro do produto)")
    public Pedido adicionarItem(@PathVariable long id, @RequestBody NovoItem item) {
        return restaurante.adicionarItem(id, item.produtoId(), item.quantidade());
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    @Operation(summary = "Remove um item de um pedido aberto")
    public Pedido removerItem(@PathVariable long id, @PathVariable long itemId) {
        return restaurante.removerItem(id, itemId);
    }

    @PostMapping("/{id}/fechamento")
    @Operation(summary = "Fecha a conta (precisa ter itens) e libera a mesa")
    public Pedido fechar(@PathVariable long id) { return restaurante.fecharPedido(id); }

    @PostMapping("/{id}/cancelamento")
    @Operation(summary = "Cancela o pedido e libera a mesa")
    public Pedido cancelar(@PathVariable long id) { return restaurante.cancelarPedido(id); }
}
