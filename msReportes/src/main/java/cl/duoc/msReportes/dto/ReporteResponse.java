package cl.duoc.msReportes.dto;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.Reporte;
import cl.duoc.msReportes.model.ResultadoRevision;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Reporte de un usuario sobre un compromiso")
public record ReporteResponse(
        @Schema(description = "Folio del compromiso reportado", example = "PF-LUZ-001")
        String folio,
        @Schema(description = "Id del usuario que reportó", example = "1")
        Long usuarioId,
        @Schema(description = "Empresa del compromiso", example = "Enel")
        String empresa,
        @Schema(description = "Concepto del compromiso", example = "Luz")
        String concepto,
        @Schema(description = "Motivo del reporte")
        MotivoReporte motivo,
        @Schema(description = "Comentario del usuario. Puede ser nulo", example = "El cobro incluye una multa")
        String comentario,
        @Schema(description = "Estado de la gestión del reporte")
        EstadoReporte estado,
        @Schema(description = "Respuesta dada al usuario. Nula mientras no se resuelve", example = "Verificamos tu reporte y el cobro es correcto.")
        String respuesta,
        @Schema(description = "Estado en que quedó el compromiso al resolver. Nulo mientras no se resuelve")
        ResultadoRevision estadoCompromiso,
        @Schema(description = "Fecha y hora en que se creó el reporte", example = "2026-11-20T10:15:30")
        LocalDateTime fechaReporte,
        @Schema(description = "Fecha y hora de la última actualización", example = "2026-11-21T09:00:00")
        LocalDateTime fechaActualizacion) {
    public static ReporteResponse desde(Reporte r) {
        return new ReporteResponse(r.getFolio(), r.getUsuarioId(), r.getEmpresa(), r.getConcepto(), r.getMotivo(),
                r.getComentario(), r.getEstado(), r.getRespuesta(), r.getEstadoCompromiso(),
                r.getFechaReporte(), r.getFechaActualizacion());
    }
}
