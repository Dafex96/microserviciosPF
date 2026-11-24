package cl.duoc.msReportes.config;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.Reporte;
import cl.duoc.msReportes.repository.ReporteRepository;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-22T15:00:00Z"), ZoneId.of("America/Santiago"));

    @Mock
    ReporteRepository reportes;

    @Test
    void relojUsaLaZonaDeChile() {
        assertEquals(ZoneId.of("America/Santiago"), new AppConfig().clock().getZone());
    }

    @Test
    void creaElBuilderDeRestClient() {
        assertNotNull(new AppConfig().restClientBuilder());
    }

    @Test
    void swaggerTieneTituloYVersion() {
        OpenAPI api = new SwaggerConfig().swaggerInfo();
        assertEquals("PagoFlex - Microservicio de Reportes", api.getInfo().getTitle());
        assertEquals("1.0.0", api.getInfo().getVersion());
    }

    @Test
    void cargaLosDatosDePruebaSiNoHayReportes() {
        when(reportes.count()).thenReturn(0L);

        new DataInitializer(reportes, RELOJ).run();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<Reporte>> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(reportes).saveAll(captor.capture());
        List<Reporte> cargados = new ArrayList<>();
        captor.getValue().forEach(cargados::add);

        assertEquals(3, cargados.size());
        assertTrue(cargados.stream().allMatch(r -> r.getEstado() == EstadoReporte.RESUELTO
                && r.getUsuarioId() == 1L && r.getRespuesta() != null && r.getEstadoCompromiso() != null));
        assertTrue(cargados.get(0).getFechaActualizacion().isAfter(cargados.get(0).getFechaReporte()));
    }

    @Test
    void noVuelveACargarSiYaHayReportes() {
        when(reportes.count()).thenReturn(3L);

        new DataInitializer(reportes, RELOJ).run();

        verify(reportes, never()).saveAll(any());
    }
}
