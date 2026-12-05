package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estado en que queda un compromiso tras resolver un reporte. En JSON se usa la etiqueta; al recibir también se acepta el nombre sin distinguir tildes ni mayúsculas", type = "string", allowableValues = {"Pendiente", "Anulado"})
public enum ResultadoRevision {
    @Schema(description = "El compromiso se reactiva y vuelve a cobrarse")
    PENDIENTE("Pendiente"),
    @Schema(description = "El compromiso se anula y ya no se cobra")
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
