package cl.duoc.msReportes.model;

import java.text.Normalizer;

final class Etiquetas {

    private Etiquetas() {
    }

    static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.trim().replace('_', ' ').toLowerCase();
    }
}
