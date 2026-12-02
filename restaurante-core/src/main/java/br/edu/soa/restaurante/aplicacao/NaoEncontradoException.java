package br.edu.soa.restaurante.aplicacao;

/** Lançada quando o registro pedido não existe (vira 404 no REST). */
public class NaoEncontradoException extends RegraException {
    public NaoEncontradoException(String mensagem) { super(mensagem); }
}
