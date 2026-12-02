package br.edu.soa.restaurante.contrato;

import br.edu.soa.restaurante.dominio.Categoria;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(name = "CategoriaService", targetNamespace = Soap.NS)
public interface CategoriaService {

    @WebMethod List<Categoria> listarCategorias();

    @WebMethod Categoria salvarCategoria(@WebParam(name = "categoria") Categoria categoria);

    @WebMethod void excluirCategoria(@WebParam(name = "id") long id);
}
