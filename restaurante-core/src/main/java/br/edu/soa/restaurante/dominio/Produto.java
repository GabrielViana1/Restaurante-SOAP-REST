package br.edu.soa.restaurante.dominio;

import java.math.BigDecimal;

/** Item do cardápio. */
public class Produto {
    private long id;
    private long categoriaId;
    private String categoriaNome;   // preenchido nas consultas (facilita o cardápio)
    private String nome;
    private String descricao = "";
    private String imagem = "";     // URL da foto
    private BigDecimal preco = BigDecimal.ZERO;
    private String porcao = "";
    private boolean disponivel = true;

    public Produto() { }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(long categoriaId) { this.categoriaId = categoriaId; }
    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public String getPorcao() { return porcao; }
    public void setPorcao(String porcao) { this.porcao = porcao; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    @Override public String toString() { return nome + " - R$ " + preco; }
}
