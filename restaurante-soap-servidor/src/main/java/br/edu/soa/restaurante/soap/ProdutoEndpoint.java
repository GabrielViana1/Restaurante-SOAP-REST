package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.contrato.ProdutoService;
import br.edu.soa.restaurante.contrato.Soap;
import br.edu.soa.restaurante.dominio.Produto;
import jakarta.jws.WebService;
import java.util.List;

@WebService(endpointInterface = "br.edu.soa.restaurante.contrato.ProdutoService",
        serviceName = "ProdutoService", portName = "ProdutoPort", targetNamespace = Soap.NS)
public class ProdutoEndpoint implements ProdutoService {

    @Override public List<Produto> listarProdutos() { return Contexto.restaurante().listarProdutos(); }
    @Override public Produto salvarProduto(Produto p) { return Contexto.restaurante().salvarProduto(p); }
    @Override public void excluirProduto(long id) { Contexto.restaurante().excluirProduto(id); }
}
