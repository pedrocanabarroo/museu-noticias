package br.museu.noticias.service;

/** Violação de uma regra de negócio. A mensagem é feita para ser exibida ao usuário. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
