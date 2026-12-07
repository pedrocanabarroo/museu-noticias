package br.museu.noticias;

import br.museu.noticias.util.Alerta;
import br.museu.noticias.util.ConexaoFactory;
import br.museu.noticias.util.Navegador;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.sql.Connection;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Testa a conexão antes de abrir qualquer tela, para dar uma mensagem clara se falhar
        try (Connection conexao = ConexaoFactory.getConexao()) {
            conexao.isValid(2);
        } catch (Exception e) {
            Alerta.erro("Não foi possível conectar ao banco de dados.\n\n" + e.getMessage());
            Platform.exit();
            return;
        }

        Navegador.inicializar(stage);
        stage.setTitle("Museu Treze de Maio - Módulo de Notícias");
        stage.setResizable(true);
        stage.setMinWidth(720);
        stage.setMinHeight(620);
        stage.setFullScreenExitHint("Pressione ESC ou F11 para sair da tela cheia");
        Navegador.trocarTela("TelaInicialView");
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
