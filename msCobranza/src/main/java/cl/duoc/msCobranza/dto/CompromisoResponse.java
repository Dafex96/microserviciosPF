package cl.duoc.msCobranza.dto;

import cl.duoc.msCobranza.model.Compromiso;
import cl.duoc.msCobranza.model.EstadoCompromiso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Compromiso de pago de un usuario con una empresa")
public record CompromisoResponse(
        @Schema(description = "Identificador único del compromiso", example = "PF-LUZ-001") String folio,
        @Schema(description = "Id del usuario en el microservicio de Usuarios", example = "1") Long usuarioId,
        @Schema(description = "RUT del usuario", example = "12.345.678-5") String rutUsuario,
        @Schema(description = "Nombre del usuario", example = "María Pérez") String nombreUsuario,
        @Schema(description = "Empresa a la que se debe pagar", example = "Enel") String empresa,
        @Schema(description = "Concepto del cobro", example = "Luz") String concepto,
        @Schema(description = "Monto original en pesos chilenos", example = "28000") Integer monto,
        @Schema(description = "Fecha de vencimiento", example = "2026-11-25") LocalDate vencimiento,
        @Schema(description = "Estado actual del compromiso") EstadoCompromiso estado,
        @Schema(description = "Recargo en pesos que se suma al monto cuando el compromiso está Vencido", example = "1500") Integer recargo,
        @Schema(description = "Número de cuota con formato n/total. Vacío si el compromiso no está en cuotas", example = "1/3") String numeroCuota,
        @Schema(description = "Identificador del plan de cuotas al que pertenece. Nulo si no está en cuotas", example = "6f1c2b9e-5a3d-4c1f-8f2a-9b7d3e4a1c20") String planId,
        @Schema(description = "Monto que se debe pagar hoy: monto, más recargo si está Vencido", example = "28000") int montoAPagar
) {
    public static CompromisoResponse desde(Compromiso c) {
        return new CompromisoResponse(c.getFolio(), c.getUsuarioId(), c.getRutUsuario(), c.getNombreUsuario(),
                c.getEmpresa(), c.getConcepto(), c.getMonto(), c.getVencimiento(), c.getEstado(),
                c.getRecargo(), c.getNumeroCuota(), c.getPlanId(), c.montoAPagar());
    }
}
