package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ResultadoRevision {
    PENDIENTE("Pendiente"),
    ANULADO("Anulado");

    private final String etiqueta;

    ResultadoRevision(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static ResultadoRevision desde(String valor) {
        if (valor == null) {
            return null;
        }
        String buscado = Etiquetas.normalizar(valor);
        for (ResultadoRevision r : values()) {
            if (Etiquetas.normalizar(r.etiqueta).equals(buscado) || Etiquetas.normalizar(r.name()).equals(buscado)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Resultado no válido (use 'Pendiente' o 'Anulado'): " + valor);
    }
}
