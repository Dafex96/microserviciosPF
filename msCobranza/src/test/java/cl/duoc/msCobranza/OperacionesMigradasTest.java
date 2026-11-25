package cl.duoc.msCobranza;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.exception.ReglaNegocioException;
import cl.duoc.msCobranza.model.EstadoCompromiso;
import cl.duoc.msCobranza.service.CobranzaService;
import cl.duoc.msCobranza.service.CuotasService;
import cl.duoc.msCobranza.service.EjecutivoService;
import cl.duoc.msCobranza.service.ServicioAsociadoService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OperacionesMigradasTest {
    private static final String RUT_CLIENTE = "12.345.678-5";
    private static final HttpServer SIMULADOR = iniciarSimulador();

    @Autowired ServicioAsociadoService servicios;
    @Autowired CobranzaService cobranza;
    @Autowired CuotasService cuotas;
    @Autowired EjecutivoService ejecutivos;
    @Autowired Clock clock;

    @DynamicPropertySource
    static void configurarApis(DynamicPropertyRegistry registro) {
        registro.add("pagoflex.usuarios.url", OperacionesMigradasTest::url);
        registro.add("pagoflex.reportes.url", OperacionesMigradasTest::url);
    }

    @AfterAll
    static void detenerSimulador() {
        SIMULADOR.stop(0);
    }

    @Test
    void registraServicioYCompromisoEnLaMismaBase() {
        var servicio = servicios.registrar(1L, "Internet", RUT_CLIENTE, "Internet de prueba");
        assertEquals("Internet", servicio.nombreEmpresa());
        assertTrue(servicios.listar(1L).contains(servicio));
        assertTrue(cobranza.listar(1L, null).stream().anyMatch(c -> c.concepto().equals(servicio.alias())));
    }

    @Test
    void planDistribuyeSaldoYAplazamientoActualizaCuotasPosteriores() {
        servicios.registrar(1L, "Internet", RUT_CLIENTE, "Cuotas de prueba");
        String folio = cobranza.listar(1L, null).stream()
                .filter(c -> c.concepto().equals("Cuotas de prueba")).findFirst().orElseThrow().folio();
        List<CompromisoResponse> plan = cuotas.crear(folio, 1L, 3);
        assertEquals(23_000, plan.stream().mapToInt(CompromisoResponse::monto).sum());
        assertEquals(1, plan.stream().map(CompromisoResponse::planId).distinct().count());
        assertEquals("1/3", plan.getFirst().numeroCuota());

        List<CompromisoResponse> aplazadas = cuotas.aplazar(folio, 1L);
        assertEquals(3, aplazadas.size());
        assertEquals(plan.getFirst().vencimiento().plusMonths(1), aplazadas.getFirst().vencimiento());
        assertTrue(aplazadas.getFirst().monto() > plan.getFirst().monto());
        assertThrows(ReglaNegocioException.class, () -> cuotas.aplazar(folio, 1L));
    }

    @Test
    void ejecutivoGestionaLasCuotasDeSuEmpresa() {
        LocalDate vence = LocalDate.now(clock).plusDays(10);
        var plan = ejecutivos.crear(3L, RUT_CLIENTE, "Matrícula de prueba", 10_001, vence, 2);
        String folio = plan.getFirst().folio();
        assertEquals("Duoc Uc", plan.getFirst().empresa());
        assertEquals(2, ejecutivos.listar(3L).stream().filter(c -> "Matrícula de prueba".equals(c.concepto())).count());

        var modificada = ejecutivos.modificar(3L, folio, 5_500, vence.plusDays(1));
        assertEquals(5_500, modificada.monto());
        assertEquals(EstadoCompromiso.ANULADO, ejecutivos.anular(3L, folio, "Prueba").estado());
        assertThrows(ReglaNegocioException.class, () -> ejecutivos.listar(1L));
    }

    private static String url() {
        return "http://127.0.0.1:" + SIMULADOR.getAddress().getPort();
    }

    private static HttpServer iniciarSimulador() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            String cliente = """
                    {"id":1,"rut":"12.345.678-5","nombre":"Cliente de prueba","rolNombre":"CLIENTE"}
                    """;
            String ejecutivo = """
                    {"id":3,"correo":"carla@duocuc.cl","rolNombre":"EJECUTIVO"}
                    """;
            server.createContext("/", intercambio -> {
                String respuesta = switch (intercambio.getRequestURI().getPath()) {
                    case "/api/usuarios/1" -> cliente;
                    case "/api/usuarios/3" -> ejecutivo;
                    case "/api/usuarios/buscar" -> "[" + cliente + "]";
                    default -> null;
                };
                try (intercambio) {
                    if (respuesta == null) {
                        intercambio.sendResponseHeaders(404, -1);
                    } else {
                        byte[] body = respuesta.getBytes(StandardCharsets.UTF_8);
                        intercambio.getResponseHeaders().set("Content-Type", "application/json");
                        intercambio.sendResponseHeaders(200, body.length);
                        intercambio.getResponseBody().write(body);
                    }
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo iniciar el simulador HTTP", e);
        }
    }
}