package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EstadoReporte {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    RESUELTO("Resuelto");

    private final String etiqueta;

    EstadoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static EstadoReporte desde(String valor) {
        if (valor == null) {
            return null;
        }
        String buscado = Etiquetas.normalizar(valor);
        for (EstadoReporte e : values()) {
            if (Etiquetas.normalizar(e.etiqueta).equals(buscado) || Etiquetas.normalizar(e.name()).equals(buscado)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de reporte no válido: " + valor);
    }
}
