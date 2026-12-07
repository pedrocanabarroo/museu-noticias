package br.museu.noticias.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões JDBC com o MySQL.
 * As credenciais NÃO ficam no código: são lidas de config/db.properties
 * (arquivo ignorado pelo Git). O repositório traz apenas config/db.properties.example.
 */
public final class ConexaoFactory {

    private static final Path ARQUIVO_CONFIG = Path.of("config", "db.properties");

    private static Properties config;

    private ConexaoFactory() {
    }

    /** Abre uma nova conexão. Quem chamou é responsável por fechá-la (try-with-resources). */
    public static Connection getConexao() throws SQLException {
        Properties p = carregarConfig();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.usuario"),
                p.getProperty("db.senha"));
    }

    private static synchronized Properties carregarConfig() {
        if (config != null) {
            return config;
        }
        if (!Files.exists(ARQUIVO_CONFIG)) {
            throw new IllegalStateException(
                    "Arquivo de configuração não encontrado: " + ARQUIVO_CONFIG
                    + "\nCopie config/db.properties.example para config/db.properties e preencha com os dados do seu MySQL.");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(ARQUIVO_CONFIG)) {
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + ARQUIVO_CONFIG, e);
        }
        for (String chave : new String[]{"db.url", "db.usuario", "db.senha"}) {
            if (p.getProperty(chave) == null) {
                throw new IllegalStateException("A chave '" + chave + "' está ausente em " + ARQUIVO_CONFIG);
            }
        }
        config = p;
        return config;
    }
}
