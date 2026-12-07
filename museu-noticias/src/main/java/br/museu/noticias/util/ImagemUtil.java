package br.museu.noticias.util;

import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

/**
 * Imagens de capa: o arquivo é copiado para a pasta uploads/ (com nome único) e o banco guarda
 * apenas o caminho relativo. Na leitura, se o arquivo não existir, usa a logo do museu como padrão.
 */
public final class ImagemUtil {

    private static final Path PASTA_UPLOADS = Path.of("uploads");
    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024; // 5 MB
    private static final Set<String> EXTENSOES = Set.of("png", "jpg", "jpeg", "gif");

    private ImagemUtil() {
    }

    /** Copia a imagem escolhida para uploads/ e devolve o caminho relativo a ser salvo no banco. */
    public static String copiarParaUploads(File origem) throws IOException {
        String nome = origem.getName().toLowerCase();
        int ponto = nome.lastIndexOf('.');
        String extensao = ponto >= 0 ? nome.substring(ponto + 1) : "";
        if (!EXTENSOES.contains(extensao)) {
            throw new IOException("Formato de imagem não suportado. Use PNG, JPG ou GIF.");
        }
        if (origem.length() > TAMANHO_MAXIMO) {
            throw new IOException("A imagem deve ter no máximo 5 MB.");
        }
        Files.createDirectories(PASTA_UPLOADS);
        String novoNome = UUID.randomUUID() + "." + extensao;
        Files.copy(origem.toPath(), PASTA_UPLOADS.resolve(novoNome));
        return "uploads/" + novoNome;
    }

    /** Carrega a capa no tamanho pedido; se não houver arquivo, devolve a logo padrão. */
    public static Image carregar(String caminho, double largura, double altura) {
        if (caminho != null && !caminho.isBlank()) {
            File arquivo = new File(caminho);
            if (arquivo.isFile()) {
                return new Image(arquivo.toURI().toString(), largura, altura, true, true);
            }
        }
        InputStream padrao = ImagemUtil.class.getResourceAsStream("/img/logo-museu.png");
        return padrao == null ? null : new Image(padrao, largura, altura, true, true);
    }
}
