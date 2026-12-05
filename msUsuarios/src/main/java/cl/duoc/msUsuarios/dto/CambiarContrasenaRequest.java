package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos para cambiar la contraseña estando con sesión iniciada")
public record CambiarContrasenaRequest(
        @Schema(description = "Contraseña actual", example = "Clave.123", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Ingresa tu contraseña actual") String actual,
        @Schema(description = "Mínimo 6 caracteres, con mayúscula, minúscula, número y carácter especial, sin espacios", example = "NuevaClave.1", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Ingresa la nueva contraseña")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{6,}$",
        message = "La contraseña debe tener al menos 6 caracteres, una mayúscula, una minúscula, un número y un carácter especial, sin espacios")
        String nueva) {
}
