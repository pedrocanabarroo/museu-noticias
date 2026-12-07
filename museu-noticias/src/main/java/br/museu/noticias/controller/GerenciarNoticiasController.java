package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.service.NoticiaService;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Formato;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Lista todas as notícias (de qualquer situação) para o editor/administrador. */
public class GerenciarNoticiasController {

    @FXML
    private TableView<Noticia> tblNoticias;
    @FXML
    private TableColumn<Noticia, String> colTitulo;
    @FXML
    private TableColumn<Noticia, String> colCategoria;
    @FXML
    private TableColumn<Noticia, String> colSituacao;
    @FXML
    private TableColumn<Noticia, String> colDestaque;
    @FXML
    private TableColumn<Noticia, String> colDataPublicacao;

    private final NoticiaService noticiaService = new NoticiaService();

    @FXML
    private void initialize() {
        tblNoticias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNome()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSituacao().toString()));
        colDestaque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDestaque() ? "Sim" : "Não"));
        colDataPublicacao.setCellValueFactory(c -> new SimpleStringProperty(Formato.data(c.getValue().getDataPublicacao())));
        carregar();
    }

    private void carregar() {
        try {
            tblNoticias.setItems(FXCollections.observableArrayList(
                    noticiaService.listarParaGestao(Sessao.getUsuarioLogado())));
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private Noticia selecionada() {
        Noticia noticia = tblNoticias.getSelectionModel().getSelectedItem();
        if (noticia == null) {
            Alerta.aviso("Selecione uma notícia na tabela.");
        }
        return noticia;
    }

    @FXML
    private void novaNoticia() {
        CadastroNoticiaController tela = Navegador.trocarTela("CadastroNoticiaView");
        tela.setTelaRetorno("GerenciarNoticiasView");
    }

    @FXML
    private void editarNoticia() {
        Noticia noticia = selecionada();
        if (noticia == null) {
            return;
        }
        CadastroNoticiaController tela = Navegador.trocarTela("CadastroNoticiaView");
        tela.setTelaRetorno("GerenciarNoticiasView");
        tela.prepararEdicao(noticia);
    }

    @FXML
    private void alternarDestaque() {
        Noticia noticia = selecionada();
        if (noticia == null) {
            return;
        }
        try {
            noticiaService.alternarDestaque(noticia.getId(), Sessao.getUsuarioLogado());
            carregar();
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    @FXML
    private void arquivarNoticia() {
        Noticia noticia = selecionada();
        if (noticia == null) {
            return;
        }
        if (!Alerta.confirmar("Arquivar a notícia \"" + noticia.getTitulo()
                + "\"?\nEla deixará de aparecer no feed.")) {
            return;
        }
        try {
            noticiaService.arquivar(noticia.getId(), Sessao.getUsuarioLogado());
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
