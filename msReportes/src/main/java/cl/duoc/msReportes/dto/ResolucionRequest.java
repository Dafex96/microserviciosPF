package cl.duoc.msReportes.dto;

import cl.duoc.msReportes.model.ResultadoRevision;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Resolución de un reporte")
public record ResolucionRequest(
        @Schema(description = "Estado en que queda el compromiso: \"Pendiente\" (se reactiva) o \"Anulado\"",
                example = "Pendiente")
        @NotNull ResultadoRevision estadoCompromiso,
        @Schema(description = "Respuesta para el usuario. Si no se envía se usa una respuesta estándar",
                example = "Verificamos tu reporte y el cobro es correcto.")
        @Size(max = 500) String respuesta
) {
}
