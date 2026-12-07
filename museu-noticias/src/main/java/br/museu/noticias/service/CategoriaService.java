package br.museu.noticias.service;

import br.museu.noticias.dao.CategoriaDao;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Usuario;

import java.util.List;
import java.util.Optional;

/** Regras de negócio de categorias. Gerenciar categorias é permissão do administrador. */
public class CategoriaService {

    private final CategoriaDao categoriaDao = new CategoriaDao();

    public List<Categoria> listarTodas(Usuario solicitante) {
        exigirLogado(solicitante);
        return categoriaDao.listarTodos();
    }

    /** Categorias que podem ser escolhidas ao cadastrar uma notícia. */
    public List<Categoria> listarAtivas(Usuario solicitante) {
        exigirLogado(solicitante);
        return categoriaDao.listarAtivas();
    }

    public Categoria salvar(Categoria categoria, Usuario solicitante) {
        exigirAdministrador(solicitante);
        if (categoria.getNome().length() > 80) {
            throw new RegraNegocioException("O nome da categoria deve ter no máximo 80 caracteres.");
        }
        if (categoria.getDescricao() != null && categoria.getDescricao().length() > 255) {
            throw new RegraNegocioException("A descrição deve ter no máximo 255 caracteres.");
        }
        Optional<Categoria> mesmoNome = categoriaDao.buscarPorNome(categoria.getNome());
        if (mesmoNome.isPresent() && !mesmoNome.get().getId().equals(categoria.getId())) {
            throw new RegraNegocioException("Já existe uma categoria com este nome.");
        }
        if (categoria.isNova()) {
            return categoriaDao.inserir(categoria);
        }
        categoriaDao.atualizar(categoria);
        return categoria;
    }

    /** Em vez de excluir (o que quebraria as notícias da categoria), ativa/desativa. */
    public Categoria alternarAtiva(int id, Usuario solicitante) {
        exigirAdministrador(solicitante);
        Categoria categoria = categoriaDao.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));
        categoria.setAtiva(!categoria.isAtiva());
        categoriaDao.atualizar(categoria);
        return categoria;
    }

    private void exigirLogado(Usuario solicitante) {
        if (solicitante == null) {
            throw new RegraNegocioException("É preciso estar logado.");
        }
    }

    private void exigirAdministrador(Usuario solicitante) {
        if (solicitante == null || !solicitante.getPerfil().podeGerenciarCategorias()) {
            throw new RegraNegocioException("Você não tem permissão para gerenciar categorias.");
        }
    }
}
