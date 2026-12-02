package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.dominio.Categoria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorias")
public class CategoriaController {

    private final Restaurante restaurante;

    public CategoriaController(Restaurante restaurante) { this.restaurante = restaurante; }

    @GetMapping
    @Operation(summary = "Lista as categorias")
    public List<Categoria> listar() { return restaurante.listarCategorias(); }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma categoria")
    public Categoria buscar(@PathVariable long id) { return restaurante.buscarCategoria(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra uma categoria")
    public Categoria criar(@RequestBody Categoria categoria) {
        categoria.setId(0);
        return restaurante.salvarCategoria(categoria);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera uma categoria")
    public Categoria alterar(@PathVariable long id, @RequestBody Categoria categoria) {
        categoria.setId(id);
        return restaurante.salvarCategoria(categoria);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma categoria sem produtos")
    public void excluir(@PathVariable long id) { restaurante.excluirCategoria(id); }
}
