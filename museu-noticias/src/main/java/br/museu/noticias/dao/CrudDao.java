package br.museu.noticias.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrato comum dos DAOs (interface genérica).
 * Cada entidade tem sua implementação, que sabe o SQL da sua tabela.
 */
public interface CrudDao<T> {

    /** Insere e devolve a própria entidade já com o id gerado pelo banco. */
    T inserir(T entidade);

    void atualizar(T entidade);

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();
}
