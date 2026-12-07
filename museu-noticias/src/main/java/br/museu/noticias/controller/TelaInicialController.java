package br.museu.noticias.controller;

import br.museu.noticias.util.Navegador;
import javafx.fxml.FXML;

/** Tela inicial: leva para o login ou para o cadastro. */
public class TelaInicialController {

    @FXML
    private void abrirTelaLogin() {
        Navegador.trocarTela("LoginView");
    }

    @FXML
    private void abrirTelaCadastro() {
        Navegador.trocarTela("CadastroUsuarioView");
    }
}
