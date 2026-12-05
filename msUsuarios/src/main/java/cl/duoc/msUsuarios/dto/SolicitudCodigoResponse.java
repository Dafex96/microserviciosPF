package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de solicitar un código de recuperación")
public record SolicitudCodigoResponse(
        @Schema(description = "Mensaje para mostrar al usuario", example = "Si el correo existe, enviamos un código")
        String mensaje,
        @Schema(description = "Minutos de vigencia del código", example = "10")
        int minutosExpiracion,
        @Schema(description = "Solo en desarrollo (usuarios.recuperacion.exponer-codigo=true)", example = "123456")
        String codigoDesarrollo) {
}
