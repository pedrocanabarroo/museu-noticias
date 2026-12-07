package br.museu.noticias.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hash de senhas com BCrypt. O BCrypt gera um "salt" aleatório a cada hash e o embute
 * no resultado, então a mesma senha produz hashes diferentes, e a verificação continua possível.
 */
public final class HashSenha {

    private static final int CUSTO = 10;

    private HashSenha() {
    }

    public static String gerar(String senhaPura) {
        return BCrypt.hashpw(senhaPura, BCrypt.gensalt(CUSTO));
    }

    public static boolean verificar(String senhaPura, String hash) {
        if (senhaPura == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(senhaPura, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash em formato inválido
        }
    }
}
