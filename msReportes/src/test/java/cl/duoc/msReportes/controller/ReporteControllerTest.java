package cl.duoc.msReportes.controller;

import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.ResultadoRevision;
import cl.duoc.msReportes.service.ReporteService;
import cl.duoc.msReportes.service.ConversacionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteControllerTest {

    @Mock
    ReporteService servicio;
    @Mock
    ConversacionService conversacion;
    @InjectMocks
    ReporteController controller;

    private ReporteResponse respuesta(EstadoReporte estado) {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 22, 12, 0);
        return new ReporteResponse("PF-1", 1L, "Enel", "Luz", MotivoReporte.OTRO, "comentario", estado, null, null, fecha, fecha);
    }

    @BeforeEach
    void contextoHttp() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/reportes");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void registrarResponde201ConLocation() {
        ReporteRequest req = new ReporteRequest("PF-1", 1L, MotivoReporte.OTRO, "comentario");
        when(conversacion.abrir("Bearer cliente", req, new ConversacionService.Entrada(null, null, null))).thenReturn(respuesta(EstadoReporte.PENDIENTE));

        ResponseEntity<ReporteResponse> r = controller.registrar(req, "Bearer cliente");

        assertEquals(201, r.getStatusCode().value());
        assertTrue(r.getHeaders().getLocation().toString().endsWith("/api/reportes/PF-1"));
    }

    @Test
    void listarConvierteElEstadoDeTexto() {
        when(conversacion.listarReportes("Bearer cliente", 1L, EstadoReporte.EN_PROCESO)).thenReturn(List.of(respuesta(EstadoReporte.EN_PROCESO)));
        assertEquals(1, controller.listar(1L, "En proceso", "Bearer cliente").size());
    }

    @Test
    void listarSinFiltros() {
        when(conversacion.listarReportes("Bearer agente", null, null)).thenReturn(List.of());
        assertTrue(controller.listar(null, null, "Bearer agente").isEmpty());
    }

    @Test
    void resumenYMotivos() {
        when(conversacion.empresaDeAgente("Bearer agente")).thenReturn("Duoc Uc");
        when(servicio.resumenEmpresa("Duoc Uc")).thenReturn(new ResumenResponse(3, 1, 1, 1));
        when(servicio.motivos()).thenReturn(List.of("Otro"));
        assertEquals(3, controller.resumen("Bearer agente").total());
        assertEquals(List.of("Otro"), controller.motivos());
    }

    @Test
    void obtenerTomarYResolver() {
        when(conversacion.obtener("PF-1", "Bearer agente")).thenReturn(respuesta(EstadoReporte.PENDIENTE));
        when(servicio.tomar("PF-1")).thenReturn(respuesta(EstadoReporte.EN_PROCESO));
        ResolucionRequest req = new ResolucionRequest(ResultadoRevision.ANULADO, null);
        when(servicio.resolver("PF-1", req)).thenReturn(respuesta(EstadoReporte.RESUELTO));

        assertEquals(EstadoReporte.PENDIENTE, controller.obtener("PF-1", "Bearer agente").estado());
        assertEquals(EstadoReporte.EN_PROCESO, controller.tomar("PF-1", "Bearer agente").estado());
        assertEquals(EstadoReporte.RESUELTO, controller.resolver("PF-1", req, "Bearer agente").estado());
    }
}
