package cl.duoc.msReportes.dto;

import cl.duoc.msReportes.model.MotivoReporte;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Problema que el usuario reporta sobre un compromiso")
public record ReporteRequest(
        @Schema(description = "Folio del compromiso (microservicio de Cobranza)", example = "PF-LUZ-001")
        @NotBlank @Size(max = 40) String folio,
        @Schema(description = "Id del usuario que reporta", example = "1")
        @NotNull @Positive Long usuarioId,
        @Schema(description = "Ya pagué por otro medio, No reconozco este cobro, El monto no corresponde u Otro",
                example = "No reconozco este cobro")
        @NotNull MotivoReporte motivo,
        @Schema(description = "Obligatorio cuando el motivo es \"Otro\"", example = "El cobro incluye una multa")
        @Size(max = 500) String comentario
) {
}
