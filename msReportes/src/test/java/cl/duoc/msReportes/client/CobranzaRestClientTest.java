package cl.duoc.msReportes.client;

import cl.duoc.msReportes.dto.CompromisoCobranza;
import cl.duoc.msReportes.exception.RecursoNoEncontradoException;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.exception.ServicioNoDisponibleException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CobranzaRestClientTest {

    private static final String BASE = "http://msCobranza/api/cobranza/compromisos/PF-1";
    private static final String JSON = "{\"folio\":\"PF-1\",\"usuarioId\":1,\"rutUsuario\":\"1-9\",\"empresa\":\"Enel\","
            + "\"concepto\":\"Luz\",\"monto\":28000,\"vencimiento\":\"2026-12-01\",\"estado\":\"En revisión\","
            + "\"recargo\":1100,\"numeroCuota\":\"\",\"montoAPagar\":28000}";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
    private final CobranzaRestClient cliente = new CobranzaRestClient(builder, "http://msCobranza");

    @Test
    void obtenerLeeElCompromisoIgnorandoCamposQueNoUsa() {
        servidor.expect(requestTo(BASE)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(JSON, MediaType.APPLICATION_JSON));

        CompromisoCobranza c = cliente.obtener("PF-1");

        assertEquals("PF-1", c.folio());
        assertEquals(1L, c.usuarioId());
        assertEquals(LocalDate.of(2026, 12, 1), c.vencimiento());
        assertEquals("En revisión", c.estado());
        servidor.verify();
    }

    @Test
    void marcarEnRevisionUsaPatch() {
        servidor.expect(requestTo(BASE + "/revision")).andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess(JSON, MediaType.APPLICATION_JSON));

        assertEquals("PF-1", cliente.marcarEnRevision("PF-1").folio());
        servidor.verify();
    }

    @Test
    void resolverRevisionUsaPatch() {
        servidor.expect(requestTo(BASE + "/resolucion")).andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess(JSON, MediaType.APPLICATION_JSON));

        assertEquals("PF-1", cliente.resolverRevision("PF-1", "Pendiente").folio());
        servidor.verify();
    }

    @Test
    void unCompromisoInexistenteEs404() {
        servidor.expect(requestTo(BASE)).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThrows(RecursoNoEncontradoException.class, () -> cliente.obtener("PF-1"));
    }

    @Test
    void unRechazoDeCobranzaEsConflicto() {
        servidor.expect(requestTo(BASE + "/revision")).andRespond(withStatus(HttpStatus.CONFLICT));
        assertThrows(ReglaNegocioException.class, () -> cliente.marcarEnRevision("PF-1"));
    }

    @Test
    void unErrorDeCobranzaEsServicioNoDisponible() {
        servidor.expect(requestTo(BASE)).andRespond(withServerError());
        assertThrows(ServicioNoDisponibleException.class, () -> cliente.obtener("PF-1"));
    }
}
