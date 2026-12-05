package cl.duoc.msCobranza.service;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.exception.RecursoNoEncontradoException;
import cl.duoc.msCobranza.exception.ReglaNegocioException;
import cl.duoc.msCobranza.model.Compromiso;
import cl.duoc.msCobranza.repository.CompromisoRepository;
import cl.duoc.msCobranza.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static cl.duoc.msCobranza.model.EstadoCompromiso.*;

@Service
public class CuotasService {
    private final CompromisoRepository compromisos;
    private final PagoRepository pagos;
    private final RestClient reportes;
    private final Clock clock;

    public CuotasService(CompromisoRepository compromisos, PagoRepository pagos, Clock clock,
                         @Value("${pagoflex.reportes.url:http://localhost:8080}") String reportesUrl) {
        this.compromisos = compromisos;
        this.pagos = pagos;
        this.clock = clock;
        this.reportes = RestClient.builder().baseUrl(reportesUrl).build();
    }

    @Transactional
    public List<CompromisoResponse> crear(String folio, Long usuarioId, int cantidad) {
        LocalDate hoy = LocalDate.now(clock);
        compromisos.marcarVencidos(hoy, PENDIENTE, VENCIDO);
        Compromiso original = buscarPropio(folio, usuarioId);
        if (!empresaAdmiteCuotas(original.getEmpresa()) ||
                (original.getEstado() != PENDIENTE && original.getEstado() != VENCIDO)
                || !original.getNumeroCuota().isBlank() || original.getPlanId() != null) {
            throw new ReglaNegocioException("Este compromiso no admite un plan de cuotas");
        }
        sinHistorial(original);
        long total = original.getMonto().longValue() + (original.getEstado() == VENCIDO ? original.getRecargo() : 0);
        if (total < cantidad || total > Integer.MAX_VALUE) {
            throw new ReglaNegocioException("El monto no permite esa cantidad de cuotas");
        }

        String planId = UUID.randomUUID().toString();
        LocalDate primeraFecha = original.getVencimiento().isAfter(hoy) ? original.getVencimiento() : hoy;
        List<Compromiso> plan = new ArrayList<>();
        for (int indice = 0; indice < cantidad; indice++) {
            Compromiso cuota = indice == 0 ? original : nuevaCuota(original);
            cuota.setEstado(PENDIENTE);
            cuota.setMonto((int) (total / cantidad + (indice < total % cantidad ? 1 : 0)));
            cuota.setVencimiento(primeraFecha.plusMonths(indice));
            cuota.setRecargo(0);
            cuota.setPlanId(planId);
            cuota.setNumeroCuota((indice + 1) + "/" + cantidad);
            plan.add(cuota);
        }
        return compromisos.saveAll(plan).stream().map(CompromisoResponse::desde).toList();
    }

    @Transactional
    public List<CompromisoResponse> aplazar(String folio, Long usuarioId) {
        compromisos.marcarVencidos(LocalDate.now(clock), PENDIENTE, VENCIDO);
        Compromiso seleccionada = buscarPropio(folio, usuarioId);
        if (!empresaAdmiteCuotas(seleccionada.getEmpresa()) || seleccionada.getPlanId() == null
                || seleccionada.getEstado() != PENDIENTE || Boolean.TRUE.equals(seleccionada.getAplazada())) {
            throw new ReglaNegocioException("Esta cuota no se puede aplazar");
        }
        int numero = numeroCuota(seleccionada);
        List<Compromiso> posteriores = compromisos.findByUsuarioIdAndPlanId(usuarioId, seleccionada.getPlanId()).stream()
                .filter(c -> c.getEstado() != ANULADO && numeroCuota(c) >= numero)
                .sorted(Comparator.comparingInt(CuotasService::numeroCuota)).toList();
        if (posteriores.stream().anyMatch(c -> c.getEstado() != PENDIENTE)) {
            throw new ReglaNegocioException("Las cuotas posteriores deben estar pendientes");
        }
        posteriores.forEach(this::sinHistorial);
        long nuevoMonto = (seleccionada.getMonto().longValue() * 102 + 50) / 100;
        if (nuevoMonto > Integer.MAX_VALUE) {
            throw new ReglaNegocioException("El monto de la cuota supera el máximo permitido");
        }
        seleccionada.setMonto((int) nuevoMonto);
        seleccionada.setAplazada(true);
        posteriores.forEach(c -> c.setVencimiento(c.getVencimiento().plusMonths(1)));
        return posteriores.stream().map(CompromisoResponse::desde).toList();
    }

    private Compromiso buscarPropio(String folio, Long usuarioId) {
        return compromisos.bloquearPorFolio(folio).filter(c -> usuarioId.equals(c.getUsuarioId()))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el compromiso " + folio));
    }

    private void sinHistorial(Compromiso compromiso) {
        String folio = compromiso.getFolio();
        if (pagos.existsByFolio(folio)) {
            throw new ReglaNegocioException("El compromiso tiene un pago registrado");
        }
        try {
            reportes.head().uri("/api/reportes/{folio}/existencia", folio).retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) return;
            throw new ReglaNegocioException("No se pudo verificar el historial de reportes");
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No se pudo verificar el historial de reportes");
        }
        throw new ReglaNegocioException("El compromiso tiene un reporte registrado");
    }

    private static boolean empresaAdmiteCuotas(String empresa) {
        String clave = empresa.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        return !clave.equals("duoc") && !clave.equals("duocuc");
    }

    private static int numeroCuota(Compromiso compromiso) {
        return Integer.parseInt(compromiso.getNumeroCuota().split("/", 2)[0]);
    }

    private static Compromiso nuevaCuota(Compromiso original) {
        return Compromiso.builder()
                .folio("SERV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT))
                .usuarioId(original.getUsuarioId())
                .rutUsuario(original.getRutUsuario())
                .nombreUsuario(original.getNombreUsuario())
                .empresa(original.getEmpresa())
                .concepto(original.getConcepto())
                .build();
    }
}
