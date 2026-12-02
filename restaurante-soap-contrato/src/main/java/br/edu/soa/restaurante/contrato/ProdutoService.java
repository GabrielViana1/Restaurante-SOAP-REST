package br.edu.soa.restaurante.contrato;

import br.edu.soa.restaurante.dominio.Produto;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(name = "ProdutoService", targetNamespace = Soap.NS)
public interface ProdutoService {

    @WebMethod List<Produto> listarProdutos();

    @WebMethod Produto salvarProduto(@WebParam(name = "produto") Produto produto);

    @WebMethod void excluirProduto(@WebParam(name = "id") long id);
}
