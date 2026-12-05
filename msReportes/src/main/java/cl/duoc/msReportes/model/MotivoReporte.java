package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Motivo por el que se reporta un compromiso. En JSON se usa la etiqueta; al recibir también se acepta el nombre sin distinguir tildes ni mayúsculas", type = "string", allowableValues = {"Ya pagué por otro medio", "No reconozco este cobro", "El monto no corresponde", "Otro"})
public enum MotivoReporte {
    @Schema(description = "El usuario ya pagó por otro medio")
    YA_PAGUE_POR_OTRO_MEDIO("Ya pagué por otro medio"),
    @Schema(description = "El usuario no reconoce el cobro")
    NO_RECONOZCO_COBRO("No reconozco este cobro"),
    @Schema(description = "El monto cobrado no corresponde")
    MONTO_NO_CORRESPONDE("El monto no corresponde"),
    @Schema(description = "Otro motivo; el comentario es obligatorio")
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
