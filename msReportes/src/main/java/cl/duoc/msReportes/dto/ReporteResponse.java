package cl.duoc.msReportes.dto;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.Reporte;
import cl.duoc.msReportes.model.ResultadoRevision;

import java.time.LocalDateTime;

public record ReporteResponse(
        String folio,
        Long usuarioId,
        String empresa,
        String concepto,
        MotivoReporte motivo,
        String comentario,
        EstadoReporte estado,
        String respuesta,
        ResultadoRevision estadoCompromiso,
        LocalDateTime fechaReporte,
        LocalDateTime fechaActualizacion
) {
    public static ReporteResponse desde(Reporte r) {
        return new ReporteResponse(r.getFolio(), r.getUsuarioId(), r.getEmpresa(), r.getConcepto(), r.getMotivo(),
                r.getComentario(), r.getEstado(), r.getRespuesta(), r.getEstadoCompromiso(),
                r.getFechaReporte(), r.getFechaActualizacion());
    }
}
