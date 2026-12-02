package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.dominio.Produto;
import br.edu.soa.restaurante.infraestrutura.QrCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Rotas públicas usadas pelo cardápio do celular (somente leitura). */
@RestController
@RequestMapping("/api/public")
@Tag(name = "Cardápio público")
public class PublicoController {

    private final Restaurante restaurante;

    public PublicoController(Restaurante restaurante) { this.restaurante = restaurante; }

    @GetMapping("/cardapio")
    @Operation(summary = "Produtos disponíveis de categorias ativas")
    public List<Produto> cardapio() { return restaurante.cardapio(); }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "QR Code (PNG) que abre o cardápio da mesa")
    public byte[] qr(@RequestParam int mesa) {
        // Ex.: http://localhost:8081/cardapio/index.html?mesa=2
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        return QrCode.gerar(base + "/cardapio/index.html?mesa=" + mesa);
    }
}
