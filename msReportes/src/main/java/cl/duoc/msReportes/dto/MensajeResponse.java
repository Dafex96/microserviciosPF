package cl.duoc.msReportes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Mensaje de la conversación de un reporte")
public record MensajeResponse(
        @Schema(description = "Id del mensaje", example = "1")
        Long id,
        @Schema(description = "Rol de quien escribió el mensaje", example = "CLIENTE")
        String autor,
        @Schema(description = "Texto del mensaje. Puede ser nulo si solo se adjuntó un documento", example = "Adjunto la boleta")
        String texto,
        @Schema(description = "Nombre del documento adjunto. Nulo si no hay", example = "boleta.pdf")
        String nombreArchivo,
        @Schema(description = "Fecha y hora del mensaje", example = "2026-11-20T10:15:30")
        LocalDateTime fecha) {}
