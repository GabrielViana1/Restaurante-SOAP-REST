package br.edu.soa.restaurante.rest;

import br.edu.soa.restaurante.aplicacao.NaoEncontradoException;
import br.edu.soa.restaurante.aplicacao.RegraException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converte as exceções da aplicação em respostas HTTP com JSON {"mensagem": "..."} */
@RestControllerAdvice
public class TratadorErros {

    @ExceptionHandler(NaoEncontradoException.class)
    ResponseEntity<Map<String, String>> naoEncontrado(NaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensagem", e.getMessage()));
    }

    @ExceptionHandler(RegraException.class)
    ResponseEntity<Map<String, String>> regra(RegraException e) {
        // 422 = a requisição está bem formada, mas viola uma regra do negócio
        return ResponseEntity.status(422).body(Map.of("mensagem", e.getMessage()));
    }
}
