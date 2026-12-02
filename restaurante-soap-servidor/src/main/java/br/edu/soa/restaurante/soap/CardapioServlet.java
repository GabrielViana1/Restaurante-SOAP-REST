package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.infraestrutura.QrCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * BFF (Backend for Frontend) do cardápio do celular. O navegador não fala
 * SOAP, então este servlet entrega JSON simples e somente leitura:
 *   GET /restaurante/api/public/cardapio      -> produtos disponíveis (JSON)
 *   GET /restaurante/api/public/qr?mesa=2     -> PNG do QR Code da mesa 2
 */
public class CardapioServlet extends HttpServlet {

    private final ObjectMapper json = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String caminho = req.getPathInfo();

        if ("/cardapio".equals(caminho)) {
            res.setContentType("application/json;charset=UTF-8");
            json.writeValue(res.getOutputStream(), Contexto.restaurante().cardapio());

        } else if ("/qr".equals(caminho)) {
            String mesa = req.getParameter("mesa");
            if (mesa == null || !mesa.matches("\\d{1,4}")) {
                res.sendError(400, "Informe ?mesa=NUMERO");
                return;
            }
            // Ex.: http://localhost:8080/restaurante/cardapio/index.html?mesa=2
            String base = req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort() + req.getContextPath();
            res.setContentType("image/png");
            res.getOutputStream().write(QrCode.gerar(base + "/cardapio/index.html?mesa=" + mesa));

        } else {
            res.sendError(404);
        }
    }
}
