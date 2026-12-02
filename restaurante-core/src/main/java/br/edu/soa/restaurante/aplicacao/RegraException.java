package br.edu.soa.restaurante.aplicacao;

/** Lançada quando uma regra de negócio é violada (ex.: mesa ocupada). */
public class RegraException extends RuntimeException {
    public RegraException(String mensagem) { super(mensagem); }
}
