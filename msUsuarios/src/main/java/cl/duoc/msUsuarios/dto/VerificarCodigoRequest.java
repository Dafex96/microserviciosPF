package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Verificación del código de recuperación")
public record VerificarCodigoRequest(
        @Schema(description = "Correo con el que se pidió el código", example = "sofia@gmail.com")
        @NotBlank(message = "Ingresa tu correo") String correo,
        @Schema(description = "Código de verificación recibido", example = "123456")
        @NotBlank(message = "Ingresa el código de verificación") String codigo) {
}
