package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesión")
public record LoginRequest(
        @Schema(description = "Correo o RUT", example = "sofia@gmail.com")
        @NotBlank(message = "Ingresa tu correo o RUT") String identificador,
        @Schema(description = "Contraseña del usuario", example = "cli123", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Ingresa tu contraseña") String contrasena) {
}
