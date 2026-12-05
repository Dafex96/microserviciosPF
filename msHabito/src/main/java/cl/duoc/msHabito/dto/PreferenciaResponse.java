package cl.duoc.msHabito.dto;

import cl.duoc.msHabito.model.PreferenciaAviso;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Preferencias de aviso de vencimiento de un usuario")
public record PreferenciaResponse(
        @Schema(description = "Id del usuario", example = "1") Long usuarioId,
        @Schema(description = "Si el usuario recibe avisos de vencimiento", example = "true") boolean avisosActivos,
        @Schema(description = "Días de anticipación con que se avisa (1 a 15)", example = "3") int diasAnticipacion
) {
    public static PreferenciaResponse desde(PreferenciaAviso p) {
        return new PreferenciaResponse(p.getUsuarioId(), p.getAvisosActivos(), p.getDiasAnticipacion());
    }
}
