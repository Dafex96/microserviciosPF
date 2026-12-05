package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Usuario sin datos sensibles (nunca incluye la contraseña)")
public record UsuarioResponse(
        @Schema(description = "Id del usuario", example = "1")
        Long id,
        @Schema(description = "RUT del usuario", example = "12.345.678-5")
        String rut,
        @Schema(description = "Nombre completo", example = "Camila Rojas")
        String nombre,
        @Schema(description = "Correo electrónico", example = "camila@gmail.com")
        String correo,
        @Schema(description = "Id del rol", example = "1")
        Long rolId,
        @Schema(description = "Nombre del rol", example = "CLIENTE")
        String rolNombre,
        @Schema(description = "Teléfono", example = "+56912345678")
        String telefono,
        @Schema(description = "Dirección", example = "Av. Principal 123")
        String direccion,
        @Schema(description = "Ciudad", example = "Santiago")
        String ciudad,
        @Schema(description = "Foto de perfil en Base64. Puede ser nulo")
        String avatar,
        @Schema(description = "Empresa asociada al usuario. Puede ser nulo", example = "Enel")
        String empresa) {
}
