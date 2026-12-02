package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.contrato.MesaService;
import br.edu.soa.restaurante.contrato.Soap;
import br.edu.soa.restaurante.dominio.Mesa;
import jakarta.jws.WebService;
import java.util.List;

/** Adaptador SOAP: recebe a mensagem XML e só repassa para a aplicação. */
@WebService(endpointInterface = "br.edu.soa.restaurante.contrato.MesaService",
        serviceName = "MesaService", portName = "MesaPort", targetNamespace = Soap.NS)
public class MesaEndpoint implements MesaService {

    @Override public List<Mesa> listarMesas() { return Contexto.restaurante().listarMesas(); }
    @Override public Mesa buscarMesa(long id) { return Contexto.restaurante().buscarMesa(id); }
    @Override public Mesa salvarMesa(Mesa mesa) { return Contexto.restaurante().salvarMesa(mesa); }
    @Override public void excluirMesa(long id) { Contexto.restaurante().excluirMesa(id); }
}
