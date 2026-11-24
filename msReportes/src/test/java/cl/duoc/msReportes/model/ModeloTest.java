package cl.duoc.msReportes.model;

import cl.duoc.msReportes.dto.ReporteResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ModeloTest {

    @Test
    void motivoSeBuscaPorEtiquetaONombreSinTildes() {
        assertEquals(MotivoReporte.YA_PAGUE_POR_OTRO_MEDIO, MotivoReporte.desde("Ya pagué por otro medio"));
        assertEquals(MotivoReporte.YA_PAGUE_POR_OTRO_MEDIO, MotivoReporte.desde("ya pague por otro medio"));
        assertEquals(MotivoReporte.NO_RECONOZCO_COBRO, MotivoReporte.desde("NO_RECONOZCO_COBRO"));
        assertEquals(MotivoReporte.OTRO, MotivoReporte.desde(" otro "));
        assertEquals("El monto no corresponde", MotivoReporte.MONTO_NO_CORRESPONDE.getEtiqueta());
        assertNull(MotivoReporte.desde(null));
        assertThrows(IllegalArgumentException.class, () -> MotivoReporte.desde("inexistente"));
    }

    @Test
    void estadoDeReporteSeBuscaPorEtiquetaONombre() {
        assertEquals(EstadoReporte.EN_PROCESO, EstadoReporte.desde("En proceso"));
        assertEquals(EstadoReporte.EN_PROCESO, EstadoReporte.desde("EN_PROCESO"));
        assertEquals(EstadoReporte.RESUELTO, EstadoReporte.desde("resuelto"));
        assertEquals("Pendiente", EstadoReporte.PENDIENTE.getEtiqueta());
        assertNull(EstadoReporte.desde(null));
        assertThrows(IllegalArgumentException.class, () -> EstadoReporte.desde("Cerrado"));
    }

    @Test
    void resultadoDeRevisionSoloAceptaPendienteOAnulado() {
        assertEquals(ResultadoRevision.PENDIENTE, ResultadoRevision.desde("Pendiente"));
        assertEquals(ResultadoRevision.ANULADO, ResultadoRevision.desde("anulado"));
        assertEquals("Anulado", ResultadoRevision.ANULADO.getEtiqueta());
        assertNull(ResultadoRevision.desde(null));
        assertThrows(IllegalArgumentException.class, () -> ResultadoRevision.desde("Pagado"));
    }

    @Test
    void laRespuestaMapeaElReporte() {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 22, 12, 0);
        Reporte r = Reporte.builder().folio("PF-1").usuarioId(1L).empresa("Enel").concepto("Luz")
                .motivo(MotivoReporte.OTRO).comentario("c").estado(EstadoReporte.RESUELTO).respuesta("ok")
                .estadoCompromiso(ResultadoRevision.ANULADO).fechaReporte(fecha).fechaActualizacion(fecha).build();

        ReporteResponse res = ReporteResponse.desde(r);

        assertEquals("PF-1", res.folio());
        assertEquals(MotivoReporte.OTRO, res.motivo());
        assertEquals(ResultadoRevision.ANULADO, res.estadoCompromiso());
        assertEquals("ok", res.respuesta());
    }
}
