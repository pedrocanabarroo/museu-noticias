package br.museu.noticias.util;

import br.museu.noticias.model.Perfil;
import br.museu.noticias.model.Usuario;

/** Guarda o usuário logado enquanto o aplicativo está aberto. */
public final class Sessao {

    private static Usuario usuarioLogado;

    private Sessao() {
    }

    public static void iniciar(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static boolean estaLogado() {
        return usuarioLogado != null;
    }

    /** Perfil do usuário logado, ou null se ninguém estiver logado. */
    public static Perfil getPerfil() {
        return usuarioLogado == null ? null : usuarioLogado.getPerfil();
    }
}
