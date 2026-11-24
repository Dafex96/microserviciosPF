package cl.duoc.msReportes;

import cl.duoc.msReportes.client.CobranzaClient;
import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.ResultadoRevision;
import cl.duoc.msReportes.service.ReporteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReportesIntegrationTest {

    @Autowired
    ReporteService servicio;
    @MockitoBean
    CobranzaClient cobranza;

    private CompromisoCobranza compromiso(String folio, Long usuarioId, String estado) {
        return new CompromisoCobranza(folio, usuarioId, "Enel", "Luz", 28000, LocalDate.now().plusDays(5), estado, 28000);
    }

    @Test
    void elMicroservicioCargaLosDatosDePrueba() {
        assertEquals(3, servicio.listar(1L, null).size());
        ResumenResponse resumen = servicio.resumen();
        assertEquals(3, resumen.total());
        assertEquals(3, resumen.resueltos());
        assertEquals(0, resumen.pendientes());
    }

    @Test
    void flujoCompletoDeUnReporte() {
        when(cobranza.obtener("PF-LUZ-001")).thenReturn(compromiso("PF-LUZ-001", 1L, "Pendiente"));

        ReporteResponse creado = servicio.registrar(
                new ReporteRequest("PF-LUZ-001", 1L, MotivoReporte.NO_RECONOZCO_COBRO, null));
        assertEquals(EstadoReporte.PENDIENTE, creado.estado());
        assertEquals("Enel", creado.empresa());
        verify(cobranza).marcarEnRevision("PF-LUZ-001");

        assertEquals(EstadoReporte.EN_PROCESO, servicio.tomar("PF-LUZ-001").estado());

        ReporteResponse resuelto = servicio.resolver("PF-LUZ-001", new ResolucionRequest(ResultadoRevision.ANULADO, null));
        assertEquals(EstadoReporte.RESUELTO, resuelto.estado());
        assertEquals(ResultadoRevision.ANULADO, resuelto.estadoCompromiso());
        assertNotNull(resuelto.respuesta());
        verify(cobranza).resolverRevision("PF-LUZ-001", "Anulado");

        assertEquals(4, servicio.listar(1L, null).size());
        assertEquals(1, servicio.listar(1L, EstadoReporte.RESUELTO).stream()
                .filter(r -> r.folio().equals("PF-LUZ-001")).count());
    }

    @Test
    void noSePuedeReportarDosVecesElMismoCompromiso() {
        when(cobranza.obtener("PF-AGUA-001")).thenReturn(compromiso("PF-AGUA-001", 1L, "Pendiente"));
        ReporteRequest req = new ReporteRequest("PF-AGUA-001", 1L, MotivoReporte.MONTO_NO_CORRESPONDE, null);

        servicio.registrar(req);

        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(req));
    }
}
