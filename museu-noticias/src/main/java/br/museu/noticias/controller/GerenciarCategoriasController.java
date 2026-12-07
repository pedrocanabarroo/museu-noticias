package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Lista as categorias e abre o cadastro/edição ou ativa/desativa (administrador). */
public class GerenciarCategoriasController {

    @FXML
    private TableView<Categoria> tblCategorias;
    @FXML
    private TableColumn<Categoria, String> colNome;
    @FXML
    private TableColumn<Categoria, String> colDescricao;
    @FXML
    private TableColumn<Categoria, String> colAtiva;

    private final CategoriaService categoriaService = new CategoriaService();

    @FXML
    private void initialize() {
        tblCategorias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colDescricao.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDescricao() == null ? "" : c.getValue().getDescricao()));
        colAtiva.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtiva() ? "Sim" : "Não"));
        carregar();
    }

    private void carregar() {
        try {
            tblCategorias.setItems(FXCollections.observableArrayList(
                    categoriaService.listarTodas(Sessao.getUsuarioLogado())));
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private Categoria selecionada() {
        Categoria categoria = tblCategorias.getSelectionModel().getSelectedItem();
        if (categoria == null) {
            Alerta.aviso("Selecione uma categoria na tabela.");
        }
        return categoria;
    }

    @FXML
    private void novaCategoria() {
        CadastroCategoriaController tela = Navegador.trocarTela("CadastroCategoriaView");
        tela.setTelaRetorno("GerenciarCategoriasView");
    }

    @FXML
    private void editarCategoria() {
        Categoria categoria = selecionada();
        if (categoria == null) {
            return;
        }
        CadastroCategoriaController tela = Navegador.trocarTela("CadastroCategoriaView");
        tela.setTelaRetorno("GerenciarCategoriasView");
        tela.prepararEdicao(categoria);
    }

    @FXML
    private void alternarAtiva() {
        Categoria categoria = selecionada();
        if (categoria == null) {
            return;
        }
        try {
            categoriaService.alternarAtiva(categoria.getId(), Sessao.getUsuarioLogado());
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
