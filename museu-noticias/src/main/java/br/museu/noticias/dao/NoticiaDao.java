package br.museu.noticias.dao;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela noticia. As consultas fazem JOIN com categoria e usuario (autor)
 * para devolver a notícia já com os objetos relacionados preenchidos.
 */
public class NoticiaDao implements CrudDao<Noticia> {

    private static final String SQL_BASE =
            "SELECT n.id, n.titulo, n.resumo, n.texto, n.imagem_capa, n.situacao, n.destaque, "
          + "n.data_criacao, n.data_publicacao, "
          + "c.id AS cat_id, c.nome AS cat_nome, c.descricao AS cat_descricao, c.ativa AS cat_ativa, "
          + "u.id AS aut_id, u.nome AS aut_nome, u.email AS aut_email, u.perfil AS aut_perfil, u.ativo AS aut_ativo "
          + "FROM noticia n "
          + "JOIN categoria c ON c.id = n.categoria_id "
          + "JOIN usuario u ON u.id = n.autor_id";

    @Override
    public Noticia inserir(Noticia n) {
        String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, "
                   + "situacao, destaque, data_publicacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, n.getTitulo());
            ps.setString(2, n.getResumo());
            ps.setString(3, n.getTexto());
            ps.setString(4, n.getImagemCapa());
            ps.setInt(5, n.getCategoria().getId());
            ps.setInt(6, n.getAutor().getId());
            ps.setString(7, n.getSituacao().name());
            ps.setBoolean(8, n.isDestaque());
            ps.setTimestamp(9, paraTimestamp(n.getDataPublicacao()));
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    n.setId(chaves.getInt(1));
                }
            }
            return n;
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir a notícia.", e);
        }
    }

    /** O autor não é alterado na edição. */
    @Override
    public void atualizar(Noticia n) {
        String sql = "UPDATE noticia SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, categoria_id = ?, "
                   + "situacao = ?, destaque = ?, data_publicacao = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, n.getTitulo());
            ps.setString(2, n.getResumo());
            ps.setString(3, n.getTexto());
            ps.setString(4, n.getImagemCapa());
            ps.setInt(5, n.getCategoria().getId());
            ps.setString(6, n.getSituacao().name());
            ps.setBoolean(7, n.isDestaque());
            ps.setTimestamp(8, paraTimestamp(n.getDataPublicacao()));
            ps.setInt(9, n.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar a notícia.", e);
        }
    }

    @Override
    public Optional<Noticia> buscarPorId(int id) {
        String sql = SQL_BASE + " WHERE n.id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar a notícia.", e);
        }
    }

    /** Todas as notícias, de qualquer situação (usada na tela de gerenciamento). */
    @Override
    public List<Noticia> listarTodos() {
        String sql = SQL_BASE + " ORDER BY COALESCE(n.data_publicacao, n.data_criacao) DESC, n.id DESC";
        List<Noticia> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar as notícias.", e);
        }
    }

    /**
     * Feed: somente notícias PUBLICADAS, da mais recente para a mais antiga.
     * Os filtros são opcionais (null/vazio = sem filtro). O SQL só recebe trechos fixos;
     * todos os valores digitados entram como parâmetros (?) do PreparedStatement.
     */
    public List<Noticia> listarPublicadas(String palavraChave, Integer categoriaId) {
        StringBuilder sql = new StringBuilder(SQL_BASE).append(" WHERE n.situacao = 'PUBLICADA'");
        List<Object> parametros = new ArrayList<>();

        if (categoriaId != null) {
            sql.append(" AND n.categoria_id = ?");
            parametros.add(categoriaId);
        }
        if (palavraChave != null && !palavraChave.isBlank()) {
            sql.append(" AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?)");
            String termo = "%" + escaparLike(palavraChave.trim()) + "%";
            parametros.add(termo);
            parametros.add(termo);
            parametros.add(termo);
        }
        sql.append(" ORDER BY n.data_publicacao DESC, n.id DESC");

        List<Noticia> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar o feed de notícias.", e);
        }
    }

    /** Faz % e _ digitados pelo usuário valerem como texto comum no LIKE. */
    private String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private Timestamp paraTimestamp(LocalDateTime data) {
        return data == null ? null : Timestamp.valueOf(data);
    }

    private LocalDateTime paraDataHora(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private Noticia mapear(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("cat_id"));
        categoria.setNome(rs.getString("cat_nome"));
        categoria.setDescricao(rs.getString("cat_descricao"));
        categoria.setAtiva(rs.getBoolean("cat_ativa"));

        Usuario autor = new Usuario();   // sem senha: o feed não precisa dela
        autor.setId(rs.getInt("aut_id"));
        autor.setNome(rs.getString("aut_nome"));
        autor.setEmail(rs.getString("aut_email"));
        autor.setPerfil(Perfil.valueOf(rs.getString("aut_perfil")));
        autor.setAtivo(rs.getBoolean("aut_ativo"));

        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setCategoria(categoria);
        n.setAutor(autor);
        n.setSituacao(Situacao.valueOf(rs.getString("situacao")));
        n.setDestaque(rs.getBoolean("destaque"));
        n.setDataCriacao(paraDataHora(rs.getTimestamp("data_criacao")));
        n.setDataPublicacao(paraDataHora(rs.getTimestamp("data_publicacao")));
        return n;
    }
}
