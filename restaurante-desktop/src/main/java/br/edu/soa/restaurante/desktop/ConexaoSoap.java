package br.edu.soa.restaurante.desktop;

import br.edu.soa.restaurante.contrato.*;
import jakarta.xml.ws.Service;
import java.net.MalformedURLException;
import java.net.URL;
import javax.xml.namespace.QName;

/**
 * Cria os "proxies" SOAP. Chamar um método do proxy = enviar uma mensagem
 * SOAP/XML para o Tomcat e receber a resposta convertida em objeto Java.
 */
public final class ConexaoSoap {

    private static final String BASE = "http://localhost:8080/restaurante/soap/";

    private ConexaoSoap() { }

    public static MesaService mesas()           { return criar("mesas", "MesaService", "MesaPort", MesaService.class); }
    public static CategoriaService categorias() { return criar("categorias", "CategoriaService", "CategoriaPort", CategoriaService.class); }
    public static ProdutoService produtos()     { return criar("produtos", "ProdutoService", "ProdutoPort", ProdutoService.class); }
    public static PedidoService pedidos()       { return criar("pedidos", "PedidoService", "PedidoPort", PedidoService.class); }

    private static <T> T criar(String caminho, String servico, String porta, Class<T> tipo) {
        try {
            URL wsdl = new URL(BASE + caminho + "?wsdl");
            Service service = Service.create(wsdl, new QName(Soap.NS, servico));
            return service.getPort(new QName(Soap.NS, porta), tipo);
        } catch (MalformedURLException e) {
            throw new IllegalStateException(e);
        }
    }
}
