package br.museu.noticias.service;

import br.museu.noticias.dao.UsuarioDao;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.HashSenha;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Regras de negócio de usuários: login, cadastro e edição dos próprios dados. */
public class UsuarioService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final UsuarioDao usuarioDao = new UsuarioDao();

    /**
     * Valida e-mail e senha. A mensagem de erro é a mesma para e-mail inexistente e senha errada,
     * para não revelar quais e-mails estão cadastrados.
     */
    public Usuario autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new RegraNegocioException("Informe o e-mail e a senha.");
        }
        Optional<Usuario> encontrado = usuarioDao.buscarPorEmail(email.trim().toLowerCase());
        if (encontrado.isEmpty() || !HashSenha.verificar(senha, encontrado.get().getSenhaHash())) {
            throw new RegraNegocioException("E-mail ou senha inválidos.");
        }
        Usuario usuario = encontrado.get();
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Este usuário está desativado. Procure o administrador.");
        }
        return usuario;
    }

    /**
     * Cadastra um usuário. Qualquer pessoa pode se cadastrar como LEITOR (solicitante nulo);
     * apenas um administrador logado pode criar usuários com outros perfis.
     */
    public Usuario cadastrar(String nome, String email, String senha, Perfil perfil, Usuario solicitante) {
        validarNome(nome);
        validarEmail(email);
        validarSenha(senha);
        if (perfil == null) {
            throw new RegraNegocioException("Selecione o perfil de acesso.");
        }
        boolean ehAdmin = solicitante != null && solicitante.getPerfil().podeGerenciarUsuarios();
        if (perfil != Perfil.LEITOR && !ehAdmin) {
            throw new RegraNegocioException("Somente o administrador pode criar usuários com este perfil.");
        }
        if (usuarioDao.buscarPorEmail(email.trim().toLowerCase()).isPresent()) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }
        Usuario novo = new Usuario(nome, email, HashSenha.gerar(senha), perfil);
        return usuarioDao.inserir(novo);
    }

    /**
     * Atualiza os dados do próprio usuário. Se novaSenha estiver vazia, a senha atual é mantida.
     * Devolve o usuário atualizado (o controller o coloca de volta na sessão).
     */
    public Usuario atualizarMeusDados(Usuario logado, String nome, String email,
                                      String novaSenha, String confirmarSenha) {
        validarNome(nome);
        validarEmail(email);

        String emailNormalizado = email.trim().toLowerCase();
        Optional<Usuario> comEsseEmail = usuarioDao.buscarPorEmail(emailNormalizado);
        if (comEsseEmail.isPresent() && !comEsseEmail.get().getId().equals(logado.getId())) {
            throw new RegraNegocioException("Já existe outro usuário com este e-mail.");
        }

        String hash = logado.getSenhaHash();
        boolean informouNovaSenha = novaSenha != null && !novaSenha.isEmpty();
        boolean informouConfirmacao = confirmarSenha != null && !confirmarSenha.isEmpty();
        if (informouNovaSenha || informouConfirmacao) {
            if (!informouNovaSenha) {
                throw new RegraNegocioException("Informe a nova senha para alterá-la.");
            }
            validarSenha(novaSenha);
            if (!novaSenha.equals(confirmarSenha)) {
                throw new RegraNegocioException("A confirmação da senha não confere.");
            }
            hash = HashSenha.gerar(novaSenha);
        }

        // Monta uma cópia: se o banco falhar, o usuário da sessão não fica alterado pela metade.
        Usuario atualizado = new Usuario(nome, emailNormalizado, hash, logado.getPerfil());
        atualizado.setId(logado.getId());
        atualizado.setAtivo(logado.isAtivo());
        atualizado.setDataCadastro(logado.getDataCadastro());
        usuarioDao.atualizar(atualizado);
        return atualizado;
    }

    // ---------------------------------------------------------------- administração de usuários

    public List<Usuario> listarTodos(Usuario solicitante) {
        exigirAdministrador(solicitante);
        return usuarioDao.listarTodos();
    }

    /** O administrador não pode alterar o próprio perfil (garante que sempre exista um admin ativo). */
    public Usuario alterarPerfil(int id, Perfil novoPerfil, Usuario solicitante) {
        exigirAdministrador(solicitante);
        if (novoPerfil == null) {
            throw new RegraNegocioException("Selecione o novo perfil.");
        }
        if (solicitante.getId() == id) {
            throw new RegraNegocioException("Você não pode alterar o seu próprio perfil.");
        }
        Usuario usuario = buscar(id);
        usuario.setPerfil(novoPerfil);
        usuarioDao.atualizar(usuario);
        return usuario;
    }

    /** O administrador não pode desativar a si mesmo. */
    public Usuario alternarAtivo(int id, Usuario solicitante) {
        exigirAdministrador(solicitante);
        if (solicitante.getId() == id) {
            throw new RegraNegocioException("Você não pode desativar o seu próprio usuário.");
        }
        Usuario usuario = buscar(id);
        usuario.setAtivo(!usuario.isAtivo());
        usuarioDao.atualizar(usuario);
        return usuario;
    }

    private Usuario buscar(int id) {
        return usuarioDao.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    private void exigirAdministrador(Usuario solicitante) {
        if (solicitante == null || !solicitante.getPerfil().podeGerenciarUsuarios()) {
            throw new RegraNegocioException("Você não tem permissão para gerenciar usuários.");
        }
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome é obrigatório.");
        }
        if (nome.trim().length() > 100) {
            throw new RegraNegocioException("O nome deve ter no máximo 100 caracteres.");
        }
    }

    private void validarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new RegraNegocioException("O e-mail é obrigatório.");
        }
        if (email.trim().length() > 150 || !EMAIL.matcher(email.trim()).matches()) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }
}
