package br.museu.noticias.model;

/** Situação de uma notícia. Somente PUBLICADA aparece no feed. */
public enum Situacao {

    RASCUNHO("Rascunho"),
    PUBLICADA("Publicada"),
    ARQUIVADA("Arquivada");

    private final String descricao;

    Situacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
