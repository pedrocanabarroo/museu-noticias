package br.museu.noticias.model;

/** Categoria de notícias (exposições, eventos, acervo, comunidade, oficinas...). */
public class Categoria extends Entidade {

    private String nome;
    private String descricao;
    private boolean ativa = true;

    public Categoria() {
    }

    public Categoria(String nome, String descricao) {
        setNome(nome);
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    /** Usado pelo ComboBox para exibir o nome. */
    @Override
    public String toString() {
        return nome;
    }
}
