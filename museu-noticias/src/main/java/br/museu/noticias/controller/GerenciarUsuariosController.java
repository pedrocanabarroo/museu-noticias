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

        // Ao selecionar um usuário na tabela, preenche o ComboBox com o perfil atual dele
        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                cbNovoPerfil.setValue(novo.getPerfil());
            } else {
                cbNovoPerfil.setValue(null);
            }
        });

        carregar(null);
    }

    private void carregar(Integer idParaSelecionar) {
        try {
            var usuarios = FXCollections.observableArrayList(
                    usuarioService.listarTodos(Sessao.getUsuarioLogado()));
            tblUsuarios.setItems(usuarios);
            tblUsuarios.refresh();
            if (idParaSelecionar != null) {
                usuarios.stream()
                        .filter(u -> idParaSelecionar.equals(u.getId()))
                        .findFirst()
                        .ifPresent(u -> tblUsuarios.getSelectionModel().select(u));
            }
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
        Perfil novoPerfil = cbNovoPerfil.getValue();
        if (novoPerfil == null) {
            Alerta.aviso("Selecione o novo perfil na caixa ao lado do botão.");
            return;
        }
        if (novoPerfil == usuario.getPerfil()) {
            Alerta.aviso("Escolha um perfil diferente do atual (" + usuario.getPerfil() + ") antes de clicar em Alterar Perfil.");
            return;
        }
        try {
            Usuario atualizado = usuarioService.alterarPerfil(usuario.getId(), novoPerfil, Sessao.getUsuarioLogado());
            carregar(atualizado.getId());
            Alerta.info("Perfil de \"" + atualizado.getNome() + "\" alterado para " + atualizado.getPerfil() + ".");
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
            Usuario atualizado = usuarioService.alternarAtivo(usuario.getId(), Sessao.getUsuarioLogado());
            carregar(atualizado.getId());
            Alerta.info("Usuário \"" + atualizado.getNome() + "\" agora está "
                    + (atualizado.isAtivo() ? "ativo" : "desativado") + ".");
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
