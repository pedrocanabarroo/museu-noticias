package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.model.Situacao;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NoticiaService;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.ImagemUtil;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Cadastro e edição de notícia (editor/administrador). */
public class CadastroNoticiaController {

    private static final String TELA_GERENCIAR = "GerenciarNoticiasView";
    private static final String SEM_IMAGEM = "Nenhuma imagem selecionada";

    @FXML
    private Button btnVoltarMenu;
    @FXML
    private Label lblTituloCadastro;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtAutor;
    @FXML
    private DatePicker dpDataPublicacao;
    @FXML
    private ComboBox<Categoria> cbCategoria;
    @FXML
    private ComboBox<Situacao> cbSituacao;
    @FXML
    private CheckBox chkDestaque;
    @FXML
    private Button btnSelecionarImagem;
    @FXML
    private Label lblNomeArquivoImagem;
    @FXML
    private TextArea txtResumo;
    @FXML
    private TextArea txtConteudo;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();

    private Noticia emEdicao;
    private File imagemEscolhida;
    private String telaRetorno = "MenuPrincipalView";

    @FXML
    private void initialize() {
        txtAutor.setText(Sessao.getUsuarioLogado().getNome());
        cbSituacao.getItems().setAll(Situacao.values());
        cbSituacao.setValue(Situacao.RASCUNHO);
        try {
            cbCategoria.getItems().setAll(categoriaService.listarAtivas(Sessao.getUsuarioLogado()));
        } catch (RegraNegocioException | DaoException e) {
            Alerta.erro(e.getMessage());
        }
    }

    public void setTelaRetorno(String telaRetorno) {
        this.telaRetorno = telaRetorno;
        if (btnVoltarMenu != null) {
            btnVoltarMenu.setText(TELA_GERENCIAR.equals(telaRetorno) ? "Voltar" : "Voltar ao Menu");
        }
    }

    /** Coloca a tela em modo de edição, preenchida com os dados da notícia. */
    public void prepararEdicao(Noticia noticia) {
        this.emEdicao = noticia;
        lblTituloCadastro.setText("Editar Notícia - Museu Treze de Maio");
        preencher(noticia);
    }

    private void preencher(Noticia n) {
        txtTitulo.setText(n.getTitulo());
        txtAutor.setText(n.getAutor().getNome());
        txtResumo.setText(n.getResumo());
        txtConteudo.setText(n.getTexto());
        chkDestaque.setSelected(n.isDestaque());
        cbSituacao.setValue(n.getSituacao());
        dpDataPublicacao.setValue(n.getDataPublicacao() == null ? null : n.getDataPublicacao().toLocalDate());
        if (!cbCategoria.getItems().contains(n.getCategoria())) {
            cbCategoria.getItems().add(n.getCategoria());   // categoria hoje desativada, mas já usada
        }
        cbCategoria.setValue(n.getCategoria());
        imagemEscolhida = null;
        lblNomeArquivoImagem.setText(n.getImagemCapa() == null ? SEM_IMAGEM : new File(n.getImagemCapa()).getName());
    }

    @FXML
    private void selecionarImagem() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecionar imagem de capa");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens (PNG, JPG, GIF)", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File arquivo = chooser.showOpenDialog(btnSelecionarImagem.getScene().getWindow());
        if (arquivo != null) {
            imagemEscolhida = arquivo;
            lblNomeArquivoImagem.setText(arquivo.getName());
        }
    }

    @FXML
    private void salvarNoticia() {
        String imagemCopiada = null;
        try {
            // Monta uma cópia para não alterar emEdicao se alguma validação ou gravação falhar.
            Noticia n = new Noticia();
            if (emEdicao != null) {
                n.setId(emEdicao.getId());
                n.setAutor(emEdicao.getAutor());
                n.setDataCriacao(emEdicao.getDataCriacao());
                n.setImagemCapa(emEdicao.getImagemCapa());
            }
            n.setTitulo(txtTitulo.getText());
            n.setResumo(txtResumo.getText());
            n.setTexto(txtConteudo.getText());
            n.setCategoria(cbCategoria.getValue());
            n.setSituacao(cbSituacao.getValue());
            n.setDestaque(chkDestaque.isSelected());
            n.setDataPublicacao(dataEscolhida(emEdicao));

            // Valida as regras de negócio antes de copiar a imagem para uploads/
            noticiaService.validar(n, Sessao.getUsuarioLogado());
            if (imagemEscolhida != null) {
                imagemCopiada = ImagemUtil.copiarParaUploads(imagemEscolhida);
                n.setImagemCapa(imagemCopiada);
            }

            noticiaService.salvar(n, Sessao.getUsuarioLogado());
            Alerta.info("Notícia salva com sucesso!");

            if (TELA_GERENCIAR.equals(telaRetorno)) {
                voltarMenu();
            } else {
                emEdicao = null;
                limparCampos();
            }
        } catch (IllegalArgumentException | RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (IOException e) {
            Alerta.erro("Não foi possível salvar a imagem de capa:\n" + e.getMessage());
        } catch (DaoException e) {
            apagarSeCopiada(imagemCopiada);
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    private void apagarSeCopiada(String caminho) {
        if (caminho == null) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(caminho));
        } catch (IOException ignored) {
            // falha ao limpar arquivo órfão não deve esconder o erro original do banco
        }
    }

    /**
     * Converte a data do DatePicker em data/hora. Mantém a data/hora original se o dia não mudou
     * (para não alterar a ordem no feed ao apenas editar o texto).
     */
    private LocalDateTime dataEscolhida(Noticia original) {
        LocalDate dia = dpDataPublicacao.getValue();
        if (dia == null) {
            return null;
        }
        LocalDateTime atual = original == null ? null : original.getDataPublicacao();
        if (atual != null && atual.toLocalDate().equals(dia)) {
            return atual;
        }
        return dia.equals(LocalDate.now()) ? LocalDateTime.now() : dia.atStartOfDay();
    }

    @FXML
    private void limparCampos() {
        if (emEdicao != null) {
            preencher(emEdicao);   // na edição, "Limpar" restaura os valores originais
            return;
        }
        txtTitulo.clear();
        txtResumo.clear();
        txtConteudo.clear();
        cbCategoria.setValue(null);
        cbSituacao.setValue(Situacao.RASCUNHO);
        chkDestaque.setSelected(false);
        dpDataPublicacao.setValue(null);
        imagemEscolhida = null;
        lblNomeArquivoImagem.setText(SEM_IMAGEM);
    }

    @FXML
    private void voltarMenu() {
        Navegador.trocarTela(telaRetorno);
    }
}
