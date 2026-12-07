package br.museu.noticias.dao;

/** Erro de acesso ao banco. Envolve a SQLException para as camadas de cima não dependerem de JDBC. */
public class DaoException extends RuntimeException {

    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
