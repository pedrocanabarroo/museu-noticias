package br.museu.noticias.model;

/**
 * Perfis de acesso do sistema. O enum concentra as permissões de cada perfil,
 * assim o resto do código pergunta "o que este perfil pode?" em vez de comparar strings.
 */
public enum Perfil {

    ADMINISTRADOR("Administrador"),
    EDITOR("Editor"),
    LEITOR("Leitor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Gerencia usuários (ativar/desativar, mudar perfil, criar outros usuários). */
    public boolean podeGerenciarUsuarios() {
        return this == ADMINISTRADOR;
    }

    /** Gerencia categorias. */
    public boolean podeGerenciarCategorias() {
        return this == ADMINISTRADOR;
    }

    /** Cadastra, edita, publica, arquiva e destaca notícias. */
    public boolean podeGerenciarNoticias() {
        return this == ADMINISTRADOR || this == EDITOR;
    }

    /** O ComboBox e os alertas exibem o texto amigável. */
    @Override
    public String toString() {
        return descricao;
    }
}
