package br.museu.noticias.controller;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** Menu principal: mostra só as opções permitidas ao perfil do usuário logado. */
public class MenuPrincipalController {

    @FXML
    private Label lblSubtitulo;
    @FXML
    private HBox hboxEditorAdmin;
    @FXML
    private HBox hboxAdmin;
    @FXML
    private Button btnGerenciarUsuarios;

    @FXML
    private void initialize() {
        Usuario usuario = Sessao.getUsuarioLogado();
        if (usuario == null) {
            return; // não deveria ocorrer: o menu só é aberto após o login
        }
        Perfil perfil = usuario.getPerfil();
        lblSubtitulo.setText("Olá, " + usuario.getNome() + " (" + perfil + ")");
        mostrar(hboxEditorAdmin, perfil.podeGerenciarNoticias());
        mostrar(hboxAdmin, perfil.podeGerenciarCategorias());
        // A linha de usuários também contém o botão Sair: esconde só o botão de gerenciar usuários.
        mostrar(btnGerenciarUsuarios, perfil.podeGerenciarUsuarios());
    }

    @FXML
    private void abrirFeed() {
        abrir("FeedView");
    }

    @FXML
    private void abrirMeuPerfil() {
        abrir("MeuPerfilView");
    }

    @FXML
    private void abrirCadastroNoticia() {
        if (exigir(Sessao.getPerfil().podeGerenciarNoticias())) {
            abrir("CadastroNoticiaView");
        }
    }

    @FXML
    private void abrirGerenciarNoticias() {
        if (exigir(Sessao.getPerfil().podeGerenciarNoticias())) {
            abrir("GerenciarNoticiasView");
        }
    }

    @FXML
    private void abrirCadastroCategoria() {
        if (exigir(Sessao.getPerfil().podeGerenciarCategorias())) {
            abrir("CadastroCategoriaView");
        }
    }

    @FXML
    private void abrirGerenciarCategorias() {
        if (exigir(Sessao.getPerfil().podeGerenciarCategorias())) {
            abrir("GerenciarCategoriasView");
        }
    }

    @FXML
    private void abrirGerenciarUsuarios() {
        if (exigir(Sessao.getPerfil().podeGerenciarUsuarios())) {
            abrir("GerenciarUsuariosView");
        }
    }

    @FXML
    private void fazerLogout() {
        Sessao.encerrar();
        Navegador.trocarTela("TelaInicialView");
    }

    /** Esconder um botão não basta: cada ação também confere a permissão. */
    private boolean exigir(boolean permitido) {
        if (!permitido) {
            Alerta.aviso("Você não tem permissão para acessar esta área.");
        }
        return permitido;
    }

    private void abrir(String tela) {
        try {
            Navegador.trocarTela(tela);
        } catch (IllegalStateException e) {
            Alerta.erro("Não foi possível abrir a tela " + tela + ".\n" + e.getMessage());
        }
    }

    private void mostrar(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel); // managed=false faz o layout ignorar o espaço do nó escondido
    }
}
