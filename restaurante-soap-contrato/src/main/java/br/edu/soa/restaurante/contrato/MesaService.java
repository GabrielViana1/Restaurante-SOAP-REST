package br.edu.soa.restaurante.contrato;

import br.edu.soa.restaurante.dominio.Mesa;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import java.util.List;

@WebService(name = "MesaService", targetNamespace = Soap.NS)
public interface MesaService {

    @WebMethod List<Mesa> listarMesas();

    @WebMethod Mesa buscarMesa(@WebParam(name = "id") long id);

    @WebMethod Mesa salvarMesa(@WebParam(name = "mesa") Mesa mesa);

    @WebMethod void excluirMesa(@WebParam(name = "id") long id);
}
