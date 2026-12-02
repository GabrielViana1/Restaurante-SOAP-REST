package br.edu.soa.restaurante.dominio;

/** Agrupa produtos no cardápio (Massas, Bebidas...). */
public class Categoria {
    private long id;
    private String nome;
    private String descricao = "";
    private boolean ativo = true;

    public Categoria() { }

    public Categoria(long id, String nome, String descricao, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override public String toString() { return nome; }
}
