package br.museu.noticias.controller;

import br.museu.noticias.dao.DaoException;
import br.museu.noticias.model.Categoria;
import br.museu.noticias.model.Noticia;
import br.museu.noticias.service.CategoriaService;
import br.museu.noticias.service.NoticiaService;
import br.museu.noticias.service.RegraNegocioException;
import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.Formato;
import br.museu.noticias.util.ImagemUtil;
import br.museu.noticias.util.Navegador;
import br.museu.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Feed de notícias: mostra as publicadas (mais recentes primeiro), com os destaques no topo,
 * filtro por categoria e busca por palavra-chave.
 */
public class FeedController {

    @FXML
    private TextField txtBusca;
    @FXML
    private ComboBox<Categoria> cbFiltroCategoria;
    @FXML
    private VBox vboxListaNoticias;

    private final NoticiaService noticiaService = new NoticiaService();
    private final CategoriaService categoriaService = new CategoriaService();

    /** Opção "sem filtro" do combo. Não tem id, então é reconhecida por ser este objeto. */
    private final Categoria todasCategorias = new Categoria("Todas as categorias", null);

    @FXML
    private void initialize() {
        try {
            cbFiltroCategoria.getItems().add(todasCategorias);
            cbFiltroCategoria.getItems().addAll(categoriaService.listarTodas(Sessao.getUsuarioLogado()));
            cbFiltroCategoria.setValue(todasCategorias);
        } catch (RegraNegocioException | DaoException e) {
            Alerta.erro(e.getMessage());
        }
        txtBusca.setOnAction(e -> filtrarNoticias());           // Enter também busca
        cbFiltroCategoria.setOnAction(e -> filtrarNoticias());  // Trocar categoria filtra imediatamente
        carregarFeed();
    }

    @FXML
    private void filtrarNoticias() {
        carregarFeed();
    }

    private void carregarFeed() {
        vboxListaNoticias.getChildren().clear();
        try {
            Categoria filtro = cbFiltroCategoria.getValue() == todasCategorias ? null : cbFiltroCategoria.getValue();
            List<Noticia> noticias = noticiaService.listarFeed(Sessao.getUsuarioLogado(), txtBusca.getText(), filtro);

            if (noticias.isEmpty()) {
                Label vazio = new Label("Nenhuma notícia encontrada.");
                vazio.setStyle("-fx-text-fill: #6C757D; -fx-font-size: 14;");
                vboxListaNoticias.getChildren().add(vazio);
                return;
            }

            List<Noticia> destaques = noticias.stream().filter(Noticia::isDestaque).toList();
            List<Noticia> demais = noticias.stream().filter(n -> !n.isDestaque()).toList();

            if (!destaques.isEmpty()) {
                vboxListaNoticias.getChildren().add(criarTitulo("Destaques"));
                destaques.forEach(n -> vboxListaNoticias.getChildren().add(criarCartao(n, true)));
            }
            if (!demais.isEmpty()) {
                if (!destaques.isEmpty()) {
                    vboxListaNoticias.getChildren().add(criarTitulo("Mais recentes"));
                }
                demais.forEach(n -> vboxListaNoticias.getChildren().add(criarCartao(n, false)));
            }
        } catch (RegraNegocioException e) {
            Alerta.aviso(e.getMessage());
        } catch (DaoException e) {
            Alerta.erro(e.getMessage() + "\nVerifique a conexão com o banco de dados.");
        }
    }

    private Label criarTitulo(String texto) {
        Label titulo = new Label(texto);
        titulo.setFont(Font.font("System", FontWeight.BOLD, 18));
        titulo.setStyle("-fx-text-fill: #2E5A36;");
        return titulo;
    }

    /** Monta um cartão de notícia; clicar nele abre a leitura completa. */
    private Node criarCartao(Noticia n, boolean destaque) {
        ImageView capa = new ImageView(ImagemUtil.carregar(n.getImagemCapa(), 130, 90));
        capa.setFitWidth(130);
        capa.setFitHeight(90);
        capa.setPreserveRatio(true);

        Label titulo = new Label(n.getTitulo());
        titulo.setWrapText(true);
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label resumo = new Label(n.getResumo());
        resumo.setWrapText(true);

        Label meta = new Label(n.getCategoria().getNome() + "  •  "
                + Formato.data(n.getDataPublicacao()) + "  •  " + n.getAutor().getNome());
        meta.setStyle("-fx-text-fill: #6C757D; -fx-font-size: 12;");

        Label lerMais = new Label("Ler notícia completa »");
        lerMais.setStyle("-fx-text-fill: #2E5A36; -fx-font-weight: bold;");

        VBox textos = new VBox(5);
        if (destaque) {
            Label selo = new Label("★ DESTAQUE");
            selo.setStyle("-fx-text-fill: #B8860B; -fx-font-weight: bold; -fx-font-size: 11;");
            textos.getChildren().add(selo);
        }
        textos.getChildren().addAll(titulo, resumo, meta, lerMais);
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox cartao = new HBox(12, capa, textos);
        cartao.setPadding(new Insets(12));
        cartao.setCursor(Cursor.HAND);
        cartao.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-radius: 6; "
                + "-fx-border-color: " + (destaque ? "#B8860B" : "#CCCCCC") + ";"
                + (destaque ? " -fx-border-width: 2;" : ""));
        cartao.setOnMouseClicked(e -> abrirNoticia(n));
        return cartao;
    }

    private void abrirNoticia(Noticia noticia) {
        NoticiaCompletaController tela = Navegador.trocarTela("NoticiaCompletaView");
        tela.exibir(noticia);
    }

    @FXML
    private void voltarMenu() {
        Navegador.trocarTela("MenuPrincipalView");
    }
}
