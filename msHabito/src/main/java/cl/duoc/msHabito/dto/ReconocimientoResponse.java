package cl.duoc.msHabito.dto;

import cl.duoc.msHabito.model.Reconocimiento;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Reconocimiento (insignia) otorgado a un usuario")
public record ReconocimientoResponse(
        @Schema(description = "Código del reconocimiento", example = "PRIMER_PAGO_PUNTUAL") String codigo,
        @Schema(description = "Título del reconocimiento", example = "Primer pago puntual") String titulo,
        @Schema(description = "Qué se logró para obtenerlo", example = "Pagaste un compromiso a tiempo por primera vez.") String descripcion,
        @Schema(description = "Fecha y hora en que se otorgó", example = "2026-11-20T10:15:30") LocalDateTime fechaOtorgado
) {
    public static ReconocimientoResponse desde(Reconocimiento r) {
        return new ReconocimientoResponse(r.getCodigo().name(), r.getCodigo().getTitulo(),
                r.getCodigo().getDescripcion(), r.getFechaOtorgado());
    }
}
