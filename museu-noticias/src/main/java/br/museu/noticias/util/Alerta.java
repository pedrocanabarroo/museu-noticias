package br.museu.noticias.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/** Atalhos para as caixas de diálogo, para os controllers não repetirem código. */
public final class Alerta {

    private Alerta() {
    }

    public static void erro(String mensagem) {
        exibir(Alert.AlertType.ERROR, "Erro", mensagem);
    }

    public static void aviso(String mensagem) {
        exibir(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static void info(String mensagem) {
        exibir(Alert.AlertType.INFORMATION, "Informação", mensagem);
    }

    /** Pergunta Sim/Não e devolve true se o usuário confirmou. */
    public static boolean confirmar(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmação");
        alert.setHeaderText(null);
        Optional<ButtonType> resposta = alert.showAndWait();
        return resposta.isPresent() && resposta.get() == ButtonType.YES;
    }

    private static void exibir(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo, mensagem, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
