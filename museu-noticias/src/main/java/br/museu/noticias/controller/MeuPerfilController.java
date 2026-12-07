package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Edição dos dados do próprio usuário (nome, e-mail e senha). */
public class MeuPerfilController {

    @FXML
    private Label lblPerfil;
    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtNovaSenha;
    @FXML
    private PasswordField txtConfirmarSenha;

    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    private void initialize() {
        Usuario usuario = Sessao.getUsuarioLogado();
        lblPerfil.setText("Perfil de Acesso: " + usuario.getPerfil());
        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());
    }

    @FXML
    private void salvarAlteracoes() {
        try {
            Usuario atualizado = usuarioService.atualizarMeusDados(Sessao.getUsuarioLogado(),
                    txtNome.getText(), txtEmail.getText(),
                    txtNovaSenha.getText(), txtConfirmarSenha.getText());
            Sessao.iniciar(atualizado);
            txtNovaSenha.clear();
            txtConfirmarSenha.clear();
            Alerta.info("Dados atualizados com sucesso!");
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    @FXML
    private void voltarMenu() {
        Navegador.trocarTela("MenuPrincipalView");
    }
}
