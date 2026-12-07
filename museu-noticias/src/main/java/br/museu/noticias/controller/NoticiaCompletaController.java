package br.museu.noticias.controller;

import br.museu.noticias.model.Noticia;
import br.museu.noticias.util.Formato;
import br.museu.noticias.util.ImagemUtil;
import br.museu.noticias.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

/** Leitura completa de uma notícia. Quem navega para cá chama exibir(noticia). */
public class NoticiaCompletaController {

    @FXML
    private Label lblMetadados;
    @FXML
    private Label lblTituloNoticia;
    @FXML
    private ImageView imgNoticia;
    @FXML
    private Label lblResumo;
    @FXML
    private Label lblConteudo;

    public void exibir(Noticia noticia) {
        lblMetadados.setText(noticia.getCategoria().getNome()
                + "  •  " + Formato.dataHora(noticia.getDataPublicacao())
                + "  •  por " + noticia.getAutor().getNome());
        lblTituloNoticia.setText(noticia.getTitulo());
        lblResumo.setText(noticia.getResumo());
        lblConteudo.setText(noticia.getTexto());
        imgNoticia.setImage(ImagemUtil.carregar(noticia.getImagemCapa(), 760, 340));
    }

    @FXML
    private void voltarFeed() {
        Navegador.trocarTela("FeedView");
    }
}
