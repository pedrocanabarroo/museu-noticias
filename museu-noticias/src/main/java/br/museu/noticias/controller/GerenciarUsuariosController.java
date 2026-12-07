package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.service.UsuarioService;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Administração de usuários: criar, alterar perfil e ativar/desativar. */
public class GerenciarUsuariosController {

    @FXML
    private TableView<Usuario> tblUsuarios;
    @FXML
    private TableColumn<Usuario, String> colNome;
    @FXML
    private TableColumn<Usuario, String> colEmail;
    @FXML
    private TableColumn<Usuario, String> colPerfil;
    @FXML
    private TableColumn<Usuario, String> colAtivo;
    @FXML
    private ComboBox<Perfil> cbNovoPerfil;

    private final UsuarioService usuarioService = new UsuarioService();

    @FXML
    private void initialize() {
        tblUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPerfil.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPerfil().toString()));
        colAtivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtivo() ? "Sim" : "Não"));
        cbNovoPerfil.getItems().setAll(Perfil.values());
        carregar();
    }

    private void carregar() {
        try {
            tblUsuarios.setItems(FXCollections.observableArrayList(
                    usuarioService.listarTodos(Sessao.getUsuarioLogado())));
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private Usuario selecionado() {
        Usuario usuario = tblUsuarios.getSelectionModel().getSelectedItem();
        if (usuario == null) {
            Alerta.aviso("Selecione um usuário na tabela.");
        }
        return usuario;
    }

    @FXML
    private void novoUsuario() {
        CadastroUsuarioController tela = Navegador.trocarTela("CadastroUsuarioView");
        tela.setModoAdministrador(true);
    }

    @FXML
    private void alterarPerfil() {
        Usuario usuario = selecionado();
        if (usuario == null) {
            return;
        }
        try {
            usuarioService.alterarPerfil(usuario.getId(), cbNovoPerfil.getValue(), Sessao.getUsuarioLogado());
            carregar();
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    @FXML
    private void alternarAtivo() {
        Usuario usuario = selecionado();
        if (usuario == null) {
            return;
        }
        try {
            usuarioService.alternarAtivo(usuario.getId(), Sessao.getUsuarioLogado());
            carregar();
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    @FXML
    private void voltarMenu() {
        Navegador.trocarTela("MenuPrincipalView");
    }
}
