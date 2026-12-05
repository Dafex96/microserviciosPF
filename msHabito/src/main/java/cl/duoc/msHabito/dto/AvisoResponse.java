package cl.duoc.msHabito.dto;

import cl.duoc.msHabito.model.TipoAviso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Aviso de vencimiento de un compromiso pendiente")
public record AvisoResponse(
        @Schema(description = "Tipo de aviso según cercanía del vencimiento") TipoAviso tipo,
        @Schema(description = "Folio del compromiso", example = "PF-LUZ-001") String folio,
        @Schema(description = "Empresa a la que se debe pagar", example = "Enel") String empresa,
        @Schema(description = "Concepto del cobro", example = "Luz") String concepto,
        @Schema(description = "Fecha de vencimiento", example = "2026-11-25") LocalDate vencimiento,
        @Schema(description = "Días que faltan para el vencimiento (negativo si ya venció)") long diasRestantes,
        @Schema(description = "Monto que se debe pagar hoy, en pesos chilenos", example = "28000") Integer montoAPagar,
        @Schema(description = "Mensaje listo para mostrar al usuario", example = "Tu cuenta de Luz vence en 3 días") String mensaje
) {
}
