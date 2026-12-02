package br.edu.soa.restaurante.soap;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.infraestrutura.JdbcRepositorio;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Executado quando o Tomcat sobe a aplicação: lê o db.properties e monta
 * Restaurante + JdbcRepositorio (banco restaurante_soap). Todos os
 * endpoints SOAP e o servlet do cardápio usam esta mesma instância.
 */
public class Contexto implements ServletContextListener {

    private static Restaurante restaurante;

    public static Restaurante restaurante() { return restaurante; }

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        Properties db = new Properties();
        try (InputStream in = Contexto.class.getResourceAsStream("/db.properties")) {
            db.load(in);
        } catch (IOException | NullPointerException e) {
            throw new IllegalStateException("Arquivo db.properties não encontrado.", e);
        }
        restaurante = new Restaurante(new JdbcRepositorio(
                db.getProperty("db.url"), db.getProperty("db.usuario"), db.getProperty("db.senha")));
        System.out.println("[Restaurante SOAP] Conectado em " + db.getProperty("db.url"));
    }
}
