package br.museu.noticias.dao;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.ConexaoFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acesso à tabela usuario. Todo SQL usa PreparedStatement com parâmetros (?). */
public class UsuarioDao implements CrudDao<Usuario> {

    private static final String SQL_INSERIR =
            "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ATUALIZAR =
            "UPDATE usuario SET nome = ?, email = ?, senha_hash = ?, perfil = ?, ativo = ? WHERE id = ?";

    private static final String SQL_BUSCAR_ID =
            "SELECT id, nome, email, senha_hash, perfil, ativo, data_cadastro FROM usuario WHERE id = ?";

    private static final String SQL_BUSCAR_EMAIL =
            "SELECT id, nome, email, senha_hash, perfil, ativo, data_cadastro FROM usuario WHERE email = ?";

    private static final String SQL_LISTAR =
            "SELECT id, nome, email, senha_hash, perfil, ativo, data_cadastro FROM usuario ORDER BY nome";

    @Override
    public Usuario inserir(Usuario usuario) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getSenhaHash());
            ps.setString(4, usuario.getPerfil().name());
            ps.setBoolean(5, usuario.isAtivo());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getInt(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new DaoException("Erro ao inserir o usuário.", e);
        }
    }

    @Override
    public void atualizar(Usuario usuario) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL_ATUALIZAR)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getSenhaHash());
            ps.setString(4, usuario.getPerfil().name());
            ps.setBoolean(5, usuario.isAtivo());
            ps.setInt(6, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Erro ao atualizar o usuário.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar o usuário.", e);
        }
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Erro ao buscar o usuário por e-mail.", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DaoException("Erro ao listar os usuários.", e);
        }
    }

    /** Converte uma linha do ResultSet em um objeto Usuario. */
    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        u.setAtivo(rs.getBoolean("ativo"));
        Timestamp data = rs.getTimestamp("data_cadastro");
        if (data != null) {
            u.setDataCadastro(data.toLocalDateTime());
        }
        return u;
    }
}
