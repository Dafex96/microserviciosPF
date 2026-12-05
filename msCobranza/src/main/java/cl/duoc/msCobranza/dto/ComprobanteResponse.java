package cl.duoc.msCobranza.dto;

import cl.duoc.msCobranza.model.Pago;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Comprobante de un pago confirmado. Es inmutable: una vez emitido no se modifica")
public record ComprobanteResponse(
        @Schema(description = "Número correlativo del comprobante", example = "CPR-000001") String numero,
        @Schema(description = "Folio del compromiso que se pagó", example = "PF-LUZ-001") String folioCompromiso,
        @Schema(description = "Empresa a la que se pagó", example = "Enel") String empresa,
        @Schema(description = "Concepto del compromiso", example = "Luz") String concepto,
        @Schema(description = "Monto efectivamente pagado, en pesos chilenos (incluye recargo si estaba vencido)", example = "28000") Integer montoPagado,
        @Schema(description = "Fecha y hora en que se confirmó el pago", example = "2026-11-20T10:15:30") LocalDateTime fechaHora,
        @Schema(description = "Canal desde el que se pagó", example = "App") String canal,
        @Schema(description = "Medio de pago utilizado", example = "Tarjeta de débito") String medioPago
) {
    public static ComprobanteResponse desde(Pago p) {
        return new ComprobanteResponse(p.getNumeroComprobante(), p.getFolio(), p.getEmpresa(), p.getConcepto(),
                p.getMontoPagado(), p.getFechaHora(), p.getCanal(), p.getMedioPago());
    }
}
