package cl.duoc.msHabito.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Reconocimiento del catálogo, indicando si el usuario ya lo obtuvo")
public record CatalogoReconocimientoResponse(
        @Schema(description = "Código del reconocimiento", example = "RACHA_3") String codigo,
        @Schema(description = "Título del reconocimiento", example = "Racha de 3") String titulo,
        @Schema(description = "Qué hay que lograr para obtenerlo", example = "Pagaste 3 compromisos seguidos a tiempo.") String descripcion,
        @Schema(description = "Si el usuario ya obtuvo este reconocimiento") boolean obtenido
) {
}
