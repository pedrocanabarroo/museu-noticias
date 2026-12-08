package br.museu.noticias.service;

import br.museu.noticias.dao.NoticiaDao;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negócio de notícias.
 * - Qualquer usuário logado lê o feed (somente notícias PUBLICADAS).
 * - Editores e administradores cadastram, editam, arquivam e destacam notícias (toda a equipe do museu
 *   pode editar qualquer notícia).
 */
public class NoticiaService {

    private final NoticiaDao noticiaDao = new NoticiaDao();

    /** Feed: publicadas, da mais recente para a mais antiga, com filtros opcionais. */
    public List<Noticia> listarFeed(Usuario solicitante, String palavraChave, Categoria categoria) {
        exigirLogado(solicitante);
        Integer categoriaId = categoria == null ? null : categoria.getId();
        return noticiaDao.listarPublicadas(palavraChave, categoriaId);
    }

    /** Todas as notícias, de qualquer situação, para a tela de gerenciamento. */
    public List<Noticia> listarParaGestao(Usuario solicitante) {
        exigirGestao(solicitante);
        return noticiaDao.listarTodos();
    }

    /** Valida permissão e regras da notícia sem alterar o estado nem gravar no banco. */
    public void validar(Noticia noticia, Usuario solicitante) {
        exigirGestao(solicitante);
        if (noticia.getTitulo().length() > 200) {
            throw new RegraNegocioException("O título deve ter no máximo 200 caracteres.");
        }
        if (noticia.getResumo().length() > 500) {
            throw new RegraNegocioException("O resumo deve ter no máximo 500 caracteres.");
        }
        if (noticia.isDestaque() && noticia.getSituacao() == Situacao.RASCUNHO) {
            throw new RegraNegocioException("Apenas notícias publicadas podem ser marcadas como destaque.");
        }
        if (noticia.getSituacao() == Situacao.PUBLICADA
                && noticia.getDataPublicacao() != null
                && noticia.getDataPublicacao().isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException("A data de publicação não pode estar no futuro.");
        }
    }

    public Noticia salvar(Noticia noticia, Usuario solicitante) {
        validar(noticia, solicitante);
        if (noticia.getSituacao() == Situacao.ARQUIVADA) {
            noticia.setDestaque(false);
        }
        ajustarDataPublicacao(noticia);

        if (noticia.isNova()) {
            noticia.setAutor(solicitante);   // o autor é sempre o usuário logado
            return noticiaDao.inserir(noticia);
        }
        noticiaDao.atualizar(noticia);
        return noticia;
    }

    public Noticia alternarDestaque(int id, Usuario solicitante) {
        exigirGestao(solicitante);
        Noticia noticia = buscar(id);
        if (!noticia.isDestaque() && noticia.getSituacao() != Situacao.PUBLICADA) {
            throw new RegraNegocioException("Apenas notícias publicadas podem ser marcadas como destaque.");
        }
        noticia.setDestaque(!noticia.isDestaque());
        noticiaDao.atualizar(noticia);
        return noticia;
    }

    public Noticia arquivar(int id, Usuario solicitante) {
        exigirGestao(solicitante);
        Noticia noticia = buscar(id);
        if (noticia.getSituacao() == Situacao.ARQUIVADA) {
            throw new RegraNegocioException("Esta notícia já está arquivada.");
        }
        noticia.setSituacao(Situacao.ARQUIVADA);
        noticia.setDestaque(false);
        noticiaDao.atualizar(noticia);
        return noticia;
    }

    private Noticia buscar(int id) {
        return noticiaDao.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Notícia não encontrada."));
    }

    /**
     * Regra da data de publicação:
     * - PUBLICADA sem data: usa agora; com data futura: recusa;
     * - RASCUNHO: não tem data de publicação;
     * - ARQUIVADA: mantém a data que já tinha.
     */
    private void ajustarDataPublicacao(Noticia noticia) {
        switch (noticia.getSituacao()) {
            case PUBLICADA -> {
                LocalDateTime data = noticia.getDataPublicacao();
                if (data == null) {
                    noticia.setDataPublicacao(LocalDateTime.now());
                } else if (data.isAfter(LocalDateTime.now())) {
                    throw new RegraNegocioException("A data de publicação não pode estar no futuro.");
                }
            }
            case RASCUNHO -> noticia.setDataPublicacao(null);
            case ARQUIVADA -> { /* mantém */ }
        }
    }

    private void exigirLogado(Usuario solicitante) {
        if (solicitante == null) {
            throw new RegraNegocioException("É preciso estar logado.");
        }
    }

    private void exigirGestao(Usuario solicitante) {
        if (solicitante == null || !solicitante.getPerfil().podeGerenciarNoticias()) {
            throw new RegraNegocioException("Você não tem permissão para gerenciar notícias.");
        }
    }
}
