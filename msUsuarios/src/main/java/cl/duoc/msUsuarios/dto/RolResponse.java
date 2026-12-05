package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Rol de usuario")
public record RolResponse(
        @Schema(description = "Id del rol: 1 CLIENTE, 2 AGENTE, 3 EJECUTIVO", example = "1")
        Long id,
        @Schema(description = "Nombre del rol", example = "CLIENTE")
        String nombre) {
}
