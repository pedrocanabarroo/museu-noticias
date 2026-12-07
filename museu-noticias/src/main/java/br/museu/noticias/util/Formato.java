package br.museu.noticias.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formatação de datas para exibição nas telas. */
public final class Formato {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() {
    }

    public static String data(LocalDateTime data) {
        return data == null ? "-" : data.format(DATA);
    }

    public static String dataHora(LocalDateTime data) {
        return data == null ? "-" : data.format(DATA_HORA);
    }
}
