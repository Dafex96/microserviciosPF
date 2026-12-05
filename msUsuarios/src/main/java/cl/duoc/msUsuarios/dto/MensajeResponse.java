package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con un mensaje de texto")
public record MensajeResponse(
        @Schema(description = "Mensaje para mostrar al usuario", example = "Contraseña actualizada correctamente")
        String mensaje) {
}
