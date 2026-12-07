package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtSenha;

    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    private void entrarNoSistema() {
        try {
            Usuario usuario = usuarioService.autenticar(txtEmail.getText(), txtSenha.getText());
            Sessao.iniciar(usuario);
            Navegador.trocarTela("MenuPrincipalView");
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
            txtSenha.clear();
        } catch (DaoException e) {
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    @FXML
    private void voltarTelaInicial() {
        Navegador.trocarTela("TelaInicialView");
    }
}
