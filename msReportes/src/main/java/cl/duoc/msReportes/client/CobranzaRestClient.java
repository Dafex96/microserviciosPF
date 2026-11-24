package cl.duoc.msReportes.client;

import cl.duoc.msReportes.dto.CompromisoCobranza;
import cl.duoc.msReportes.dto.ResolucionCobranzaRequest;
import cl.duoc.msReportes.exception.RecursoNoEncontradoException;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.function.Supplier;

@Component
public class CobranzaRestClient implements CobranzaClient {

    private static final String COMPROMISOS = "/api/cobranza/compromisos/{folio}";

    private final RestClient restClient;

    public CobranzaRestClient(RestClient.Builder builder,
                              @Value("${reportes.cobranza.url:http://msCobranza}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public CompromisoCobranza obtener(String folio) {
        return ejecutar(folio, () -> restClient.get()
                .uri(COMPROMISOS, folio)
                .retrieve()
                .body(CompromisoCobranza.class));
    }

    @Override
    public CompromisoCobranza marcarEnRevision(String folio) {
        return ejecutar(folio, () -> restClient.patch()
                .uri(COMPROMISOS + "/revision", folio)
                .retrieve()
                .body(CompromisoCobranza.class));
    }

    @Override
    public CompromisoCobranza resolverRevision(String folio, String estado) {
        return ejecutar(folio, () -> restClient.patch()
                .uri(COMPROMISOS + "/resolucion", folio)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ResolucionCobranzaRequest(estado))
                .retrieve()
                .body(CompromisoCobranza.class));
    }

    /** Traduce los errores HTTP de Cobranza a las excepciones de este microservicio. */
    private CompromisoCobranza ejecutar(String folio, Supplier<CompromisoCobranza> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            int estado = e.getStatusCode().value();
            if (estado == 404) {
                throw new RecursoNoEncontradoException("No existe el compromiso con folio " + folio);
            }
            if (estado >= 400 && estado < 500) {
                throw new ReglaNegocioException("Cobranza no permitió la operación sobre el compromiso " + folio
                        + " en su estado actual");
            }
            throw new ServicioNoDisponibleException("El servicio de cobranza respondió con un error", e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con el servicio de cobranza", e);
        }
    }
}
