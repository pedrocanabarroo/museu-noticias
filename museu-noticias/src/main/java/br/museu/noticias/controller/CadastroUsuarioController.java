package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Cadastro de usuário. Dois modos:
 * - público (padrão): quem ainda não tem conta só pode se cadastrar como LEITOR;
 * - administrador: aberto pela tela de gerenciar usuários, permite escolher qualquer perfil.
 */
public class CadastroUsuarioController {

    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtSenha;
    @FXML
    private ComboBox<Perfil> cbPerfil;
    @FXML
    private Button btnVoltar;

    private final UsuarioService usuarioService = new UsuarioService();
    private boolean modoAdministrador = false;

    @FXML
    private void initialize() {
        // Modo público: só LEITOR, e o combo fica travado
        cbPerfil.getItems().setAll(Perfil.LEITOR);
        cbPerfil.setValue(Perfil.LEITOR);
        cbPerfil.setDisable(true);
    }

    /** Chamado por quem abre a tela (ex.: Gerenciar Usuários) para liberar todos os perfis. */
    public void setModoAdministrador(boolean modoAdministrador) {
        this.modoAdministrador = modoAdministrador;
        if (modoAdministrador) {
            cbPerfil.getItems().setAll(Perfil.values());
            cbPerfil.setValue(Perfil.LEITOR);
            cbPerfil.setDisable(false);
            if (btnVoltar != null) {
                btnVoltar.setText("Voltar");
            }
        }
    }

    @FXML
    private void cadastrarUsuario() {
        try {
            usuarioService.cadastrar(txtNome.getText(), txtEmail.getText(), txtSenha.getText(),
                    cbPerfil.getValue(), Sessao.getUsuarioLogado());
            Alerta.info("Usuário cadastrado com sucesso!");
            voltarTelaInicial();
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    @FXML
    private void voltarTelaInicial() {
        Navegador.trocarTela(modoAdministrador ? "GerenciarUsuariosView" : "TelaInicialView");
    }
}
