package cl.duoc.msReportes.config;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MotivoReporte;
import cl.duoc.msReportes.model.Reporte;
import cl.duoc.msReportes.model.ResultadoRevision;
import cl.duoc.msReportes.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "reportes.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final long USUARIO_ID = 1L;

    private final ReporteRepository reportes;
    private final Clock clock;

    @Override
    public void run(String... args) {
        if (reportes.count() > 0) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now(clock);
        reportes.saveAll(List.of(
                resuelto("PF-HIST-101", "Enel", "Luz", MotivoReporte.YA_PAGUE_POR_OTRO_MEDIO, null,
                        ResultadoRevision.PENDIENTE,
                        "Revisamos tu reporte y no encontramos el pago, por lo que el compromiso fue reactivado.",
                        ahora.minusDays(40)),
                resuelto("PF-HIST-102", "Aguas Andinas", "Agua", MotivoReporte.NO_RECONOZCO_COBRO, null,
                        ResultadoRevision.ANULADO,
                        "Revisamos tu reporte y el cobro fue anulado.",
                        ahora.minusDays(25)),
                resuelto("PF-HIST-103", "Condominio", "Gasto común", MotivoReporte.OTRO,
                        "El gasto común incluye una multa que no corresponde",
                        ResultadoRevision.PENDIENTE,
                        "Revisamos tu reporte y el compromiso fue reactivado. Ya puedes pagarlo.",
                        ahora.minusDays(12))
        ));
        log.info("Datos de prueba de reportes cargados");
    }

    private Reporte resuelto(String folio, String empresa, String concepto, MotivoReporte motivo, String comentario,
                             ResultadoRevision resultado, String respuesta, LocalDateTime fechaReporte) {
        return Reporte.builder()
                .folio(folio).usuarioId(USUARIO_ID).empresa(empresa).concepto(concepto)
                .motivo(motivo).comentario(comentario)
                .estado(EstadoReporte.RESUELTO).respuesta(respuesta).estadoCompromiso(resultado)
                .fechaReporte(fechaReporte).fechaActualizacion(fechaReporte.plusDays(2))
                .build();
    }
}
