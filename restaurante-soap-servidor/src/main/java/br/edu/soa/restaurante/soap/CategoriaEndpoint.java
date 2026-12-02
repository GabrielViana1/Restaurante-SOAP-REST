package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.contrato.CategoriaService;
import br.edu.soa.restaurante.contrato.Soap;
import br.edu.soa.restaurante.dominio.Categoria;
import jakarta.jws.WebService;
import java.util.List;

@WebService(endpointInterface = "br.edu.soa.restaurante.contrato.CategoriaService",
        serviceName = "CategoriaService", portName = "CategoriaPort", targetNamespace = Soap.NS)
public class CategoriaEndpoint implements CategoriaService {

    @Override public List<Categoria> listarCategorias() { return Contexto.restaurante().listarCategorias(); }
    @Override public Categoria salvarCategoria(Categoria c) { return Contexto.restaurante().salvarCategoria(c); }
    @Override public void excluirCategoria(long id) { Contexto.restaurante().excluirCategoria(id); }
}
