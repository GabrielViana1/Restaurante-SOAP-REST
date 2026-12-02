package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.Restaurante;
import br.edu.soa.restaurante.infraestrutura.JdbcRepositorio;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Restaurante REST", version = "1.0",
        description = "Mesmo sistema do SOAP, agora com recursos HTTP/JSON."))
public class RestauranteApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestauranteApplication.class, args);
    }

    /** Monta o núcleo (regras + JDBC) apontando para o banco restaurante_rest. */
    @Bean
    Restaurante restaurante(@Value("${restaurante.db.url}") String url,
                            @Value("${restaurante.db.usuario}") String usuario,
                            @Value("${restaurante.db.senha}") String senha) {
        return new Restaurante(new JdbcRepositorio(url, usuario, senha));
    }
}
