package cl.duoc.msReportes;

import cl.duoc.msReportes.client.CobranzaClient;
import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.ResultadoRevision;
import cl.duoc.msReportes.service.ReporteService;
import cl.duoc.msReportes.service.ConversacionService;
import cl.duoc.msReportes.service.ConversacionService.Entrada;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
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
    private static final HttpServer USUARIOS = iniciarUsuarios();

    @Autowired
    ConversacionService conversacion;

    @DynamicPropertySource
    static void configurarUsuarios(DynamicPropertyRegistry registro) {
        registro.add("pagoflex.usuarios.url", () -> "http://localhost:" + USUARIOS.getAddress().getPort());
    }

    @AfterAll
    static void detenerUsuarios() {
        USUARIOS.stop(0);
    }

    private static HttpServer iniciarUsuarios() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/api/usuarios/sesion", intercambio -> {
                String token = intercambio.getRequestHeaders().getFirst("Authorization");
                String identidad = switch (token) {
                    case "Bearer cliente" -> "{\"id\":1,\"rolNombre\":\"CLIENTE\"}";
                    case "Bearer otro" -> "{\"id\":9,\"rolNombre\":\"CLIENTE\"}";
                    case "Bearer agente" -> "{\"id\":2,\"rolNombre\":\"AGENTE\",\"empresa\":\"Aguas Andinas\"}";
                    case "Bearer matias" -> "{\"id\":3,\"rolNombre\":\"AGENTE\",\"empresa\":\"Duoc Uc\"}";
                    default -> throw new IllegalArgumentException("Token de prueba inesperado");
                };
                byte[] cuerpo = identidad.getBytes(StandardCharsets.UTF_8);
                intercambio.getResponseHeaders().set("Content-Type", "application/json");
                intercambio.sendResponseHeaders(200, cuerpo.length);
                try (var salida = intercambio.getResponseBody()) {
                    salida.write(cuerpo);
                }
            });
            servidor.start();
            return servidor;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }


    @Autowired
    ReporteService servicio;
    @MockitoBean
    CobranzaClient cobranza;

    private CompromisoCobranza compromiso(String folio, Long usuarioId, String estado) {
        return new CompromisoCobranza(folio, usuarioId, "Aguas Andinas", "Luz", 28000, LocalDate.now().plusDays(5), estado, 28000);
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
        assertEquals("Aguas Andinas", creado.empresa());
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

    @Test
    void clienteYAgenteIntercambianMensajesYDocumentosHastaResolver() {
        String folio = "PF-TICKET";
        when(cobranza.obtener(folio)).thenReturn(compromiso(folio, 1L, "Pendiente"));
        var solicitud = new ReporteRequest(folio, 1L, MotivoReporte.MONTO_NO_CORRESPONDE, null);
        conversacion.abrir("Bearer cliente", solicitud, new Entrada("El monto subió", "cobro.txt", "QUJD"));
        assertFalse(conversacion.listarReportes("Bearer matias", null, null).stream()
                .anyMatch(reporte -> folio.equals(reporte.folio())));
        assertTrue(conversacion.listarReportes("Bearer agente", null, null).stream()
                .anyMatch(reporte -> folio.equals(reporte.folio())));
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> conversacion.exigirAgente("Bearer matias", folio)).getStatusCode().value());
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> conversacion.listar(folio, "Bearer matias")).getStatusCode().value());
        conversacion.agregar(folio, "Bearer agente", new Entrada(null, "detalle-del-cobro.txt", "REVG"));
        conversacion.agregar(folio, "Bearer agente", new Entrada("Indica la fecha", null, null));
        conversacion.agregar(folio, "Bearer cliente", new Entrada("4 de abril", null, null));
        var hilo = conversacion.listar(folio, "Bearer cliente");
        assertEquals(EstadoReporte.EN_PROCESO, hilo.estado());
        assertEquals(4, hilo.mensajes().size());
        var documentoAgente = hilo.mensajes().get(1);
        assertEquals("detalle-del-cobro.txt", documentoAgente.nombreArchivo());
        assertNull(documentoAgente.texto());
        assertArrayEquals(new byte[] {68, 69, 70},
                conversacion.adjunto(folio, documentoAgente.id(), "Bearer cliente").getArchivo());
        assertEquals("AGENTE", hilo.mensajes().get(1).autor());
        Long adjunto = hilo.mensajes().getFirst().id();
        assertArrayEquals(new byte[] {65, 66, 67}, conversacion.adjunto(folio, adjunto, "Bearer agente").getArchivo());
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> conversacion.adjunto(folio, adjunto, "Bearer otro")).getStatusCode().value());
        servicio.resolver(folio, new ResolucionRequest(ResultadoRevision.PENDIENTE, "Monto revisado"));
        assertEquals("Monto revisado", conversacion.listar(folio, "Bearer cliente").respuesta());
        assertThrows(ReglaNegocioException.class,
                () -> conversacion.agregar(folio, "Bearer cliente", new Entrada("Cerrado", null, null)));
    }
}
