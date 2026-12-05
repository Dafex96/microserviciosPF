package cl.duoc.msReportes.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estado de la gestión de un reporte. En JSON se usa la etiqueta; al recibir también se acepta el nombre (EN_PROCESO) sin distinguir tildes ni mayúsculas", type = "string", allowableValues = {"Pendiente", "En proceso", "Resuelto"})
public enum EstadoReporte {
    @Schema(description = "Reporte recibido, aún sin gestionar")
    PENDIENTE("Pendiente"),
    @Schema(description = "Reporte en gestión")
    EN_PROCESO("En proceso"),
    @Schema(description = "Reporte resuelto, con respuesta al usuario")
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
