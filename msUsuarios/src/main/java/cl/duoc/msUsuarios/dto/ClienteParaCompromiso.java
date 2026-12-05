package cl.duoc.msUsuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cliente al que se le puede crear un compromiso de pago")
public record ClienteParaCompromiso(
        @Schema(description = "RUT del cliente", example = "12.345.678-5")
        String rut,
        @Schema(description = "Nombre del cliente", example = "Camila Rojas")
        String nombre) {}
