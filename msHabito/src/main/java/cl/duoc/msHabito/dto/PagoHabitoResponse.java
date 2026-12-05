package cl.duoc.msHabito.dto;

import cl.duoc.msHabito.model.PagoHabito;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Pago registrado en el historial de hábito de un usuario")
public record PagoHabitoResponse(
        @Schema(description = "Id del usuario", example = "1") Long usuarioId,
        @Schema(description = "Folio del compromiso pagado", example = "PF-LUZ-001") String folio,
        @Schema(description = "Empresa a la que se pagó", example = "Enel") String empresa,
        @Schema(description = "Concepto del compromiso", example = "Luz") String concepto,
        @Schema(description = "Monto pagado en pesos chilenos", example = "28000") Integer monto,
        @Schema(description = "Fecha de vencimiento del compromiso", example = "2026-11-25") LocalDate vencimiento,
        @Schema(description = "Fecha en que se pagó", example = "2026-11-20") LocalDate fechaPago,
        @Schema(description = "Si se pagó hasta la fecha de vencimiento") boolean puntual,
        @Schema(description = "Días de anticipación respecto del vencimiento (negativo si se pagó con atraso)", example = "5") long diasAnticipacion
) {
    public static PagoHabitoResponse desde(PagoHabito p) {
        return new PagoHabitoResponse(p.getUsuarioId(), p.getFolio(), p.getEmpresa(), p.getConcepto(),
                p.getMonto(), p.getVencimiento(), p.getFechaPago(), p.puntual(), p.diasAnticipacion());
    }
}
