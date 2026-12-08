package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** Cadastro e edição de categoria (administrador). */
public class CadastroCategoriaController {

    private static final String TELA_GERENCIAR = "GerenciarCategoriasView";

    @FXML
    private Label lblTituloTela;
    @FXML
    private TextField txtNome;
    @FXML
    private TextArea txtDescricao;
    @FXML
    private CheckBox chkAtiva;

    private final CategoriaService categoriaService = new CategoriaService();
    private Categoria emEdicao;
    private String telaRetorno = "MenuPrincipalView";

    /** Quem abre a tela diz para onde o botão Voltar deve levar. */
    public void setTelaRetorno(String telaRetorno) {
        this.telaRetorno = telaRetorno;
    }

    public void prepararEdicao(Categoria categoria) {
        this.emEdicao = categoria;
        lblTituloTela.setText("Editar Categoria - Museu Treze de Maio");
        preencher(categoria);
    }

    private void preencher(Categoria categoria) {
        txtNome.setText(categoria.getNome());
        txtDescricao.setText(categoria.getDescricao() == null ? "" : categoria.getDescricao());
        chkAtiva.setSelected(categoria.isAtiva());
    }

    @FXML
    private void salvarCategoria() {
        try {
            // Monta uma cópia para não alterar emEdicao se alguma validação ou gravação falhar.
            Categoria categoria = new Categoria();
            if (emEdicao != null) {
                categoria.setId(emEdicao.getId());
            }
            categoria.setNome(txtNome.getText());
            categoria.setDescricao(txtDescricao.getText());
            categoria.setAtiva(chkAtiva.isSelected());
            categoriaService.salvar(categoria, Sessao.getUsuarioLogado());
            Alerta.info("Categoria salva com sucesso!");
            if (TELA_GERENCIAR.equals(telaRetorno)) {
                voltarGerenciar();
            } else {
                emEdicao = null;
                limparCampos();
            }
        } catch (IllegalArgumentException | RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    @FXML
    private void limparCampos() {
        if (emEdicao != null) {
            preencher(emEdicao);   // na edição, "Limpar" restaura os valores originais
            return;
        }
        txtNome.clear();
        txtDescricao.clear();
        chkAtiva.setSelected(true);
    }

    @FXML
    private void voltarGerenciar() {
        Navegador.trocarTela(telaRetorno);
    }
}
