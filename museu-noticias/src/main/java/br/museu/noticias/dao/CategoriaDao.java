package br.museu.noticias.dao;

import br.museu.noticias.model.Categoria;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela categoria. */
public class CategoriaDao implements CrudDao<Categoria> {

    private static final String COLUNAS = "SELECT id, nome, descricao, ativa FROM categoria";

    @Override
    public Categoria inserir(Categoria categoria) {
        String sql = "INSERT INTO categoria (nome, descricao, ativa) VALUES (?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNome());
            ps.setString(2, categoria.getDescricao());
            ps.setBoolean(3, categoria.isAtiva());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    categoria.setId(chaves.getInt(1));
                }
            }
            return categoria;
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir a categoria.", e);
        }
    }

    @Override
    public void atualizar(Categoria categoria) {
        String sql = "UPDATE categoria SET nome = ?, descricao = ?, ativa = ? WHERE id = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNome());
            ps.setString(2, categoria.getDescricao());
            ps.setBoolean(3, categoria.isAtiva());
            ps.setInt(4, categoria.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar a categoria.", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        return buscarUma(COLUNAS + " WHERE id = ?", id);
    }

    public Optional<Categoria> buscarPorNome(String nome) {
        return buscarUma(COLUNAS + " WHERE nome = ?", nome);
    }

    @Override
    public List<Categoria> listarTodos() {
        return listar(COLUNAS + " ORDER BY nome");
    }

    public List<Categoria> listarAtivas() {
        return listar(COLUNAS + " WHERE ativa = TRUE ORDER BY nome");
    }

    private Optional<Categoria> buscarUma(String sql, Object parametro) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar a categoria.", e);
        }
    }

    private List<Categoria> listar(String sql) {
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar as categorias.", e);
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("id"));
        c.setNome(rs.getString("nome"));
        c.setDescricao(rs.getString("descricao"));
        c.setAtiva(rs.getBoolean("ativa"));
        return c;
    }
}
