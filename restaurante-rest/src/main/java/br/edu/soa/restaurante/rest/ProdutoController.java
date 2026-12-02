package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.dominio.Produto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos")
public class ProdutoController {

    private final Restaurante restaurante;

    public ProdutoController(Restaurante restaurante) { this.restaurante = restaurante; }

    @GetMapping
    @Operation(summary = "Lista todos os produtos")
    public List<Produto> listar() { return restaurante.listarProdutos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um produto")
    public Produto buscar(@PathVariable long id) { return restaurante.buscarProduto(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um produto")
    public Produto criar(@RequestBody Produto produto) {
        produto.setId(0);
        return restaurante.salvarProduto(produto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera um produto")
    public Produto alterar(@PathVariable long id, @RequestBody Produto produto) {
        produto.setId(id);
        return restaurante.salvarProduto(produto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um produto que nunca foi vendido")
    public void excluir(@PathVariable long id) { restaurante.excluirProduto(id); }
}
