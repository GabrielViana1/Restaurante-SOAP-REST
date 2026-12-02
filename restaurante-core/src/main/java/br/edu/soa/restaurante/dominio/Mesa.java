package br.edu.soa.restaurante.dominio;

/** Mesa do restaurante. Fica OCUPADA enquanto tem um pedido aberto. */
public class Mesa {
    private long id;
    private int numero;
    private SituacaoMesa situacao = SituacaoMesa.LIVRE;

    public Mesa() { }

    public Mesa(long id, int numero, SituacaoMesa situacao) {
        this.id = id;
        this.numero = numero;
        this.situacao = situacao;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public SituacaoMesa getSituacao() { return situacao; }
    public void setSituacao(SituacaoMesa situacao) { this.situacao = situacao; }

    @Override public String toString() { return "Mesa " + numero + " (" + situacao + ")"; }
}
