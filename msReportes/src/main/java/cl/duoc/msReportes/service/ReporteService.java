package cl.duoc.msReportes.service;

import cl.duoc.msReportes.client.CobranzaClient;
import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.exception.RecursoNoEncontradoException;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.model.*;
import cl.duoc.msReportes.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteRepository reportes;
    private final CobranzaClient cobranza;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<ReporteResponse> listar(Long usuarioId, EstadoReporte estado) {
        List<Reporte> lista = usuarioId == null
                ? reportes.findAllByOrderByFechaReporteDescIdDesc()
                : reportes.findByUsuarioIdOrderByFechaReporteDescIdDesc(usuarioId);
        return lista.stream()
                .filter(r -> estado == null || r.getEstado() == estado)
                .map(ReporteResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listarEmpresa(String empresa, Long usuarioId, EstadoReporte estado) {
        return reportes.listarEmpresa(empresa, usuarioId, estado).stream().map(ReporteResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumenEmpresa(String empresa) {
        long pendientes = reportes.countByEstadoAndEmpresaIgnoreCase(EstadoReporte.PENDIENTE, empresa);
        long enProceso = reportes.countByEstadoAndEmpresaIgnoreCase(EstadoReporte.EN_PROCESO, empresa);
        long resueltos = reportes.countByEstadoAndEmpresaIgnoreCase(EstadoReporte.RESUELTO, empresa);
        return new ResumenResponse(pendientes + enProceso + resueltos, pendientes, enProceso, resueltos);
    }

    @Transactional(readOnly = true)
    public ReporteResponse obtener(String folio) {
        return ReporteResponse.desde(buscar(folio));
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        long pendientes = reportes.countByEstado(EstadoReporte.PENDIENTE);
        long enProceso = reportes.countByEstado(EstadoReporte.EN_PROCESO);
        long resueltos = reportes.countByEstado(EstadoReporte.RESUELTO);
        return new ResumenResponse(pendientes + enProceso + resueltos, pendientes, enProceso, resueltos);
    }

    public List<String> motivos() {
        return Arrays.stream(MotivoReporte.values()).map(MotivoReporte::getEtiqueta).toList();
    }

    @Transactional
    public ReporteResponse registrar(ReporteRequest req) {
        String folio = req.folio().trim();
        String comentario = req.comentario() == null || req.comentario().isBlank() ? null : req.comentario().trim();
        if (req.motivo() == MotivoReporte.OTRO && comentario == null) {
            throw new IllegalArgumentException("Debes indicar un comentario cuando el motivo es 'Otro'");
        }
        if (reportes.existsByFolio(folio)) {
            throw new ReglaNegocioException("Ya existe un reporte para el compromiso " + folio);
        }

        CompromisoCobranza compromiso = cobranza.obtener(folio);
        if (!req.usuarioId().equals(compromiso.usuarioId())) {
            throw new ReglaNegocioException("El compromiso " + folio + " no pertenece al usuario " + req.usuarioId());
        }
        if (!esAbierto(compromiso.estado())) {
            throw new ReglaNegocioException("Solo se puede reportar un compromiso Pendiente o Vencido; "
                    + folio + " está en estado '" + compromiso.estado() + "'");
        }

        LocalDateTime ahora = LocalDateTime.now(clock);
        Reporte reporte;
        try {
            reporte = reportes.saveAndFlush(Reporte.builder()
                    .folio(folio)
                    .usuarioId(req.usuarioId())
                    .empresa(compromiso.empresa())
                    .concepto(compromiso.concepto())
                    .motivo(req.motivo())
                    .comentario(comentario)
                    .estado(EstadoReporte.PENDIENTE)
                    .fechaReporte(ahora)
                    .fechaActualizacion(ahora)
                    .build());
        } catch (DataIntegrityViolationException e) {
            throw new ReglaNegocioException("Ya existe un reporte para el compromiso " + folio);
        }
        cobranza.marcarEnRevision(folio);
        return ReporteResponse.desde(reporte);
    }

    @Transactional
    public ReporteResponse tomar(String folio) {
        Reporte reporte = reportes.bloquearPorFolio(folio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un reporte para el compromiso " + folio));
        if (reporte.getEstado() != EstadoReporte.PENDIENTE) {
            throw new ReglaNegocioException("Solo un reporte Pendiente puede tomarse; el reporte de " + folio
                    + " está '" + reporte.getEstado().getEtiqueta() + "'");
        }
        reporte.setEstado(EstadoReporte.EN_PROCESO);
        reporte.setFechaActualizacion(LocalDateTime.now(clock));
        return ReporteResponse.desde(reporte);
    }

    @Transactional
    public ReporteResponse resolver(String folio, ResolucionRequest req) {
        Reporte reporte = reportes.bloquearPorFolio(folio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un reporte para el compromiso " + folio));
        if (reporte.getEstado() != EstadoReporte.EN_PROCESO) {
            throw new ReglaNegocioException("Solo un reporte En proceso puede resolverse; el reporte de " + folio
                    + " está '" + reporte.getEstado().getEtiqueta() + "'");
        }
        cobranza.resolverRevision(folio, req.estadoCompromiso().getEtiqueta());

        reporte.setEstado(EstadoReporte.RESUELTO);
        reporte.setEstadoCompromiso(req.estadoCompromiso());
        reporte.setRespuesta(respuestaPara(req));
        reporte.setFechaActualizacion(LocalDateTime.now(clock));
        return ReporteResponse.desde(reporte);
    }

    private Reporte buscar(String folio) {
        return reportes.findByFolio(folio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un reporte para el compromiso " + folio));
    }

    private boolean esAbierto(String estado) {
        return "Pendiente".equalsIgnoreCase(estado) || "Vencido".equalsIgnoreCase(estado);
    }

    private String respuestaPara(ResolucionRequest req) {
        if (req.respuesta() != null && !req.respuesta().isBlank()) {
            return req.respuesta().trim();
        }
        return req.estadoCompromiso() == ResultadoRevision.PENDIENTE
                ? "Revisamos tu reporte y el compromiso fue reactivado. Ya puedes pagarlo."
                : "Revisamos tu reporte y el compromiso fue anulado.";
    }
}
