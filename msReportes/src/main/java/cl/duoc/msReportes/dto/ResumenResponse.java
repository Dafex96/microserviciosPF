package cl.duoc.msReportes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cantidad de reportes por estado")
public record ResumenResponse(
        @Schema(description = "Total de reportes", example = "10")
        long total,
        @Schema(description = "Reportes en estado Pendiente", example = "4")
        long pendientes,
        @Schema(description = "Reportes en estado En proceso", example = "3")
        long enProceso,
        @Schema(description = "Reportes en estado Resuelto", example = "3")
        long resueltos) {
}
