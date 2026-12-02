package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.dominio.Mesa;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mesas")
@Tag(name = "Mesas")
public class MesaController {

    private final Restaurante restaurante;

    public MesaController(Restaurante restaurante) { this.restaurante = restaurante; }

    @GetMapping
    @Operation(summary = "Lista as mesas")
    public List<Mesa> listar() { return restaurante.listarMesas(); }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma mesa")
    public Mesa buscar(@PathVariable long id) { return restaurante.buscarMesa(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra uma mesa", description = "Envie apenas {\"numero\": 5}")
    public Mesa criar(@RequestBody Mesa mesa) {
        mesa.setId(0);
        return restaurante.salvarMesa(mesa);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Altera o número da mesa")
    public Mesa alterar(@PathVariable long id, @RequestBody Mesa mesa) {
        mesa.setId(id);
        return restaurante.salvarMesa(mesa);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui a mesa (somente se livre e sem histórico)")
    public void excluir(@PathVariable long id) { restaurante.excluirMesa(id); }
}
