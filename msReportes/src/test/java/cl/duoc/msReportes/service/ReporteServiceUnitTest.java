package cl.duoc.msReportes.service;

import cl.duoc.msReportes.client.CobranzaClient;
import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.exception.RecursoNoEncontradoException;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.exception.ServicioNoDisponibleException;
import cl.duoc.msReportes.model.*;
import cl.duoc.msReportes.repository.ReporteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReporteServiceUnitTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 22, 12, 0);

    @Mock
    ReporteRepository reportes;
    @Mock
    CobranzaClient cobranza;

    ReporteService servicio;

    @BeforeEach
    void setUp() {
        Clock reloj = Clock.fixed(Instant.parse("2026-11-22T15:00:00Z"), ZoneId.of("America/Santiago"));
        servicio = new ReporteService(reportes, cobranza, reloj);
        when(reportes.saveAndFlush(any(Reporte.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private CompromisoCobranza compromiso(Long usuarioId, String estado) {
        return new CompromisoCobranza("PF-1", usuarioId, "Enel", "Luz", 10000, LocalDate.of(2026, 12, 1), estado, 10000);
    }

    private Reporte reporte(EstadoReporte estado) {
        return Reporte.builder().id(1L).folio("PF-1").usuarioId(1L).empresa("Enel").concepto("Luz")
                .motivo(MotivoReporte.NO_RECONOZCO_COBRO).estado(estado)
                .fechaReporte(AHORA.minusDays(1)).fechaActualizacion(AHORA.minusDays(1)).build();
    }

    private void existe(Reporte r) {
        when(reportes.bloquearPorFolio(r.getFolio())).thenReturn(Optional.of(r));
    }

    @Test
    void registraUnReporteYDejaElCompromisoEnRevision() {
        when(cobranza.obtener("PF-1")).thenReturn(compromiso(1L, "Vencido"));

        ReporteResponse r = servicio.registrar(new ReporteRequest(" PF-1 ", 1L, MotivoReporte.MONTO_NO_CORRESPONDE, null));

        assertEquals("PF-1", r.folio());
        assertEquals(EstadoReporte.PENDIENTE, r.estado());
        assertEquals("Enel", r.empresa());
        assertEquals("Luz", r.concepto());
        assertNull(r.comentario());
        assertEquals(AHORA, r.fechaReporte());
        verify(cobranza).marcarEnRevision("PF-1");
    }

    @Test
    void elMotivoOtroRequiereComentarioYLoGuardaSinEspacios() {
        ReporteRequest sinComentario = new ReporteRequest("PF-1", 1L, MotivoReporte.OTRO, "   ");
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(sinComentario));
        verifyNoInteractions(cobranza);

        when(cobranza.obtener("PF-1")).thenReturn(compromiso(1L, "Pendiente"));
        ReporteResponse r = servicio.registrar(new ReporteRequest("PF-1", 1L, MotivoReporte.OTRO, " Cobro duplicado "));
        assertEquals("Cobro duplicado", r.comentario());
    }

    @Test
    void unCompromisoYaReportadoEsConflicto() {
        when(reportes.existsByFolio("PF-1")).thenReturn(true);
        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar(new ReporteRequest("PF-1", 1L, MotivoReporte.NO_RECONOZCO_COBRO, null)));
        verifyNoInteractions(cobranza);
    }

    @Test
    void noPermiteReportarElCompromisoDeOtroUsuario() {
        when(cobranza.obtener("PF-1")).thenReturn(compromiso(2L, "Pendiente"));
        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar(new ReporteRequest("PF-1", 1L, MotivoReporte.NO_RECONOZCO_COBRO, null)));
        verify(cobranza, never()).marcarEnRevision(anyString());
    }

    @Test
    void noPermiteReportarUnCompromisoQueNoEstaAbierto() {
        when(cobranza.obtener("PF-1")).thenReturn(compromiso(1L, "Pagado"));
        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar(new ReporteRequest("PF-1", 1L, MotivoReporte.NO_RECONOZCO_COBRO, null)));
        verify(cobranza, never()).marcarEnRevision(anyString());
    }

    @Test
    void unReporteSimultaneoNoModificaElCompromiso() {
        when(cobranza.obtener("PF-1")).thenReturn(compromiso(1L, "Pendiente"));
        when(reportes.saveAndFlush(any(Reporte.class))).thenThrow(new DataIntegrityViolationException("duplicado"));

        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar(new ReporteRequest("PF-1", 1L, MotivoReporte.NO_RECONOZCO_COBRO, null)));

        verify(cobranza, never()).marcarEnRevision("PF-1");
    }

    @Test
    void tomarPasaAEnProceso() {
        Reporte r = reporte(EstadoReporte.PENDIENTE);
        existe(r);

        ReporteResponse res = servicio.tomar("PF-1");

        assertEquals(EstadoReporte.EN_PROCESO, res.estado());
        assertEquals(AHORA, r.getFechaActualizacion());
    }

    @Test
    void soloSePuedeTomarUnReportePendiente() {
        existe(reporte(EstadoReporte.EN_PROCESO));
        assertThrows(ReglaNegocioException.class, () -> servicio.tomar("PF-1"));
    }

    @Test
    void tomarUnReporteInexistente() {
        when(reportes.bloquearPorFolio("X")).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.tomar("X"));
    }

    @Test
    void resolverReactivandoUsaLaRespuestaEstandar() {
        Reporte r = reporte(EstadoReporte.EN_PROCESO);
        existe(r);

        ReporteResponse res = servicio.resolver("PF-1", new ResolucionRequest(ResultadoRevision.PENDIENTE, null));

        assertEquals(EstadoReporte.RESUELTO, res.estado());
        assertEquals(ResultadoRevision.PENDIENTE, res.estadoCompromiso());
        assertTrue(res.respuesta().contains("reactivado"));
        verify(cobranza).resolverRevision("PF-1", "Pendiente");
    }

    @Test
    void resolverAnulandoConRespuestaPropia() {
        existe(reporte(EstadoReporte.EN_PROCESO));

        ReporteResponse res = servicio.resolver("PF-1", new ResolucionRequest(ResultadoRevision.ANULADO, " Cobro duplicado "));

        assertEquals("Cobro duplicado", res.respuesta());
        verify(cobranza).resolverRevision("PF-1", "Anulado");
    }

    @Test
    void resolverAnulandoSinRespuestaUsaLaEstandar() {
        existe(reporte(EstadoReporte.EN_PROCESO));
        ReporteResponse res = servicio.resolver("PF-1", new ResolucionRequest(ResultadoRevision.ANULADO, "  "));
        assertTrue(res.respuesta().contains("anulado"));
    }

    @Test
    void soloSePuedeResolverUnReporteEnProceso() {
        existe(reporte(EstadoReporte.PENDIENTE));
        assertThrows(ReglaNegocioException.class,
                () -> servicio.resolver("PF-1", new ResolucionRequest(ResultadoRevision.PENDIENTE, null)));
        verifyNoInteractions(cobranza);
    }

    @Test
    void siCobranzaFallaElReporteNoCambia() {
        Reporte r = reporte(EstadoReporte.EN_PROCESO);
        existe(r);
        when(cobranza.resolverRevision("PF-1", "Pendiente"))
                .thenThrow(new ServicioNoDisponibleException("caído", new RuntimeException()));

        assertThrows(ServicioNoDisponibleException.class,
                () -> servicio.resolver("PF-1", new ResolucionRequest(ResultadoRevision.PENDIENTE, null)));

        assertEquals(EstadoReporte.EN_PROCESO, r.getEstado());
        assertNull(r.getRespuesta());
    }

    @Test
    void listarTodosOPorUsuarioYFiltraPorEstado() {
        when(reportes.findAllByOrderByFechaReporteDescIdDesc()).thenReturn(
                List.of(reporte(EstadoReporte.PENDIENTE), reporte(EstadoReporte.RESUELTO)));
        when(reportes.findByUsuarioIdOrderByFechaReporteDescIdDesc(1L)).thenReturn(List.of(reporte(EstadoReporte.EN_PROCESO)));

        assertEquals(2, servicio.listar(null, null).size());
        assertEquals(1, servicio.listar(null, EstadoReporte.RESUELTO).size());
        assertEquals(EstadoReporte.EN_PROCESO, servicio.listar(1L, null).get(0).estado());
    }

    @Test
    void obtenerPorFolio() {
        when(reportes.findByFolio("PF-1")).thenReturn(Optional.of(reporte(EstadoReporte.PENDIENTE)));
        assertEquals("PF-1", servicio.obtener("PF-1").folio());
    }

    @Test
    void resumenCuentaPorEstado() {
        when(reportes.countByEstado(EstadoReporte.PENDIENTE)).thenReturn(2L);
        when(reportes.countByEstado(EstadoReporte.EN_PROCESO)).thenReturn(1L);
        when(reportes.countByEstado(EstadoReporte.RESUELTO)).thenReturn(5L);

        assertEquals(new ResumenResponse(8, 2, 1, 5), servicio.resumen());
    }

    @Test
    void motivosDisponibles() {
        assertEquals(List.of("Ya pagué por otro medio", "No reconozco este cobro", "El monto no corresponde", "Otro"),
                servicio.motivos());
    }
}
