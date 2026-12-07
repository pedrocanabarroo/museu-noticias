package br.museu.noticias.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Troca as telas dentro da mesma janela. Cada tela é um arquivo .fxml em /view
 * (o nome é passado sem a extensão, ex.: "LoginView").
 */
public final class Navegador {

    private static Stage janela;

    private Navegador() {
    }

    public static void inicializar(Stage stage) {
        janela = stage;
    }

    /**
     * Carrega a tela e a coloca na janela. Devolve o controller da tela carregada,
     * para quem navegou poder passar dados (ex.: a notícia a ser exibida).
     */
    public static <T> T trocarTela(String nomeFxml) {
        URL local = Navegador.class.getResource("/view/" + nomeFxml + ".fxml");
        if (local == null) {
            throw new IllegalStateException("Tela não encontrada: /view/" + nomeFxml + ".fxml");
        }
        try {
            FXMLLoader loader = new FXMLLoader(local);
            Parent raiz = loader.load();
            if (janela.getScene() == null) {
                janela.setScene(new Scene(raiz));
            } else {
                janela.getScene().setRoot(raiz);
            }
            janela.sizeToScene();
            return loader.getController();
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar a tela " + nomeFxml + ": " + e.getMessage(), e);
        }
    }
}
