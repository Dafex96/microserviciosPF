package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos para fijar una contraseña nueva usando el código de recuperación")
public record RestablecerContrasenaRequest(
        @Schema(description = "Correo con el que se pidió el código", example = "sofia@gmail.com")
        @NotBlank(message = "Ingresa tu correo") String correo,
        @Schema(description = "Código de verificación recibido", example = "123456")
        @NotBlank(message = "Ingresa el código de verificación") String codigo,
        @Schema(description = "Mínimo 6 caracteres, con mayúscula, minúscula, número y carácter especial, sin espacios", example = "NuevaClave.1", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Ingresa la nueva contraseña")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{6,}$",
        message = "La contraseña debe tener al menos 6 caracteres, una mayúscula, una minúscula, un número y un carácter especial, sin espacios")
        String nuevaContrasena) {
}
