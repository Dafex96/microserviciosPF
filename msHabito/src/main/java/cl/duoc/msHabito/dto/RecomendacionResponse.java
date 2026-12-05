package cl.duoc.msHabito.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Recomendación personalizada según el hábito de pago del usuario")
public record RecomendacionResponse(
        @Schema(description = "Categoría de la recomendación", allowableValues = {"AVISOS", "INICIO", "ANTICIPACION", "FELICITACION", "RACHA", "MARGEN"}, example = "ANTICIPACION") String tipo,
        @Schema(description = "Título corto", example = "Anticipa tus pagos") String titulo,
        @Schema(description = "Texto de la recomendación") String mensaje
) {
}
