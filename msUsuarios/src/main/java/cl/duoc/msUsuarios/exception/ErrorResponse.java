package cl.duoc.msUsuarios.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Cuerpo de las respuestas de error")
public record ErrorResponse(
        @Schema(description = "Fecha y hora del error", example = "2026-11-20T10:15:30")
        LocalDateTime fecha,
        @Schema(description = "Código HTTP", example = "400")
        int estado,
        @Schema(description = "Descripción corta del código HTTP", example = "Bad Request")
        String error,
        @Schema(description = "Mensaje para mostrar al usuario", example = "Ingresa un correo válido")
        String mensaje,
        @Schema(description = "Mensaje de error por campo, cuando falla la validación. Puede ser nulo")
        Map<String, String> detalles) {
}
