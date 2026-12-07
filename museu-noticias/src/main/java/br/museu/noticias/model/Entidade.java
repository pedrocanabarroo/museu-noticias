package br.museu.noticias.model;

/**
 * Classe abstrata base das entidades persistidas no banco.
 * Concentra o que todas têm em comum: o identificador (chave primária).
 */
public abstract class Entidade {

    private Integer id;

    protected Entidade() {
    }

    protected Entidade(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    /** Uma entidade ainda não salva no banco não tem id. */
    public boolean isNova() {
        return id == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entidade outra = (Entidade) o;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : id.hashCode();
    }
}
