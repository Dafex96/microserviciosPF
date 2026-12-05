package cl.duoc.msHabito.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipo de aviso de vencimiento")
public enum TipoAviso {
    @Schema(description = "El compromiso ya venció")
    VENCIDO,
    @Schema(description = "El compromiso vence hoy")
    VENCE_HOY,
    @Schema(description = "El compromiso vence dentro de los días de anticipación configurados")
    PROXIMO_VENCIMIENTO
}
