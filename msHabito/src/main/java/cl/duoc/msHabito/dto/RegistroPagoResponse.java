package cl.duoc.msHabito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Resultado de registrar un pago: el pago guardado y los reconocimientos que desbloqueó")
public record RegistroPagoResponse(
        @Schema(description = "Pago registrado") PagoHabitoResponse pago,
        @Schema(description = "Reconocimientos obtenidos con este pago. Vacío si no se desbloqueó ninguno") List<ReconocimientoResponse> reconocimientosNuevos
) {
}
