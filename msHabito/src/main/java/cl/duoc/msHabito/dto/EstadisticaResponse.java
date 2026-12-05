package cl.duoc.msHabito.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen del hábito de pago de un usuario")
public record EstadisticaResponse(
        @Schema(description = "Total de pagos registrados", example = "8") int totalPagos,
        @Schema(description = "Pagos hechos hasta la fecha de vencimiento", example = "7") int pagosPuntuales,
        @Schema(description = "Pagos hechos con 5 o más días de anticipación") int pagosAnticipados,
        @Schema(description = "Porcentaje de pagos puntuales (0 a 100)") double porcentajePuntualidad,
        @Schema(description = "Pagos puntuales seguidos hasta el último pago") int rachaActual,
        @Schema(description = "Mayor cantidad de pagos puntuales seguidos alcanzada", example = "5") int mejorRacha,
        @Schema(description = "Promedio de días de anticipación (negativo si se paga con atraso)")
        double promedioDiasAnticipacion
) {
}
