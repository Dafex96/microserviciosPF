package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MotivoReporte {
    YA_PAGUE_POR_OTRO_MEDIO("Ya pagué por otro medio"),
    NO_RECONOZCO_COBRO("No reconozco este cobro"),
    MONTO_NO_CORRESPONDE("El monto no corresponde"),
    OTRO("Otro");

    private final String etiqueta;

    MotivoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static MotivoReporte desde(String valor) {
        if (valor == null) {
            return null;
        }
        String buscado = Etiquetas.normalizar(valor);
        for (MotivoReporte m : values()) {
            if (Etiquetas.normalizar(m.etiqueta).equals(buscado) || Etiquetas.normalizar(m.name()).equals(buscado)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Motivo de reporte no válido: " + valor);
    }
}
