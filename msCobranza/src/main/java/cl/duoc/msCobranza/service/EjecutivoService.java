package cl.duoc.msCobranza.service;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.exception.RecursoNoEncontradoException;
import cl.duoc.msCobranza.exception.ReglaNegocioException;
import cl.duoc.msCobranza.model.AccionEjecutivo;
import cl.duoc.msCobranza.model.Compromiso;
import cl.duoc.msCobranza.repository.CompromisoRepository;
import cl.duoc.msCobranza.repository.PagoRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static cl.duoc.msCobranza.model.EstadoCompromiso.*;

@Service
public class EjecutivoService {

    private final CompromisoRepository compromisos;
    private final PagoRepository pagos;
    private final EntityManager auditoria;
    private final Clock clock;
    private final RestClient usuarios;

    public EjecutivoService(CompromisoRepository compromisos, PagoRepository pagos, EntityManager auditoria, Clock clock,
                            @Value("${pagoflex.usuarios.url:http://localhost:8080}") String usuariosUrl) {
        this.compromisos = compromisos;
        this.pagos = pagos;
        this.auditoria = auditoria;
        this.clock = clock;
        this.usuarios = RestClient.builder().baseUrl(usuariosUrl).build();
    }

    @Transactional
    public List<CompromisoResponse> listar(Long ejecutivoId) {
        String empresa = empresaDe(ejecutivoId);
        sincronizarVencidos();
        return compromisos.findByEmpresaIgnoreCaseOrderByVencimientoAscIdAsc(empresa).stream()
                .map(CompromisoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Integer> montosPagados(Long ejecutivoId) {
        String empresa = empresaDe(ejecutivoId);
        Map<String, Integer> montos = new HashMap<>();
        pagos.findByEmpresa(empresa).forEach(pago -> montos.put(pago.getFolio(), pago.getMontoPagado()));
        return montos;
    }

    @Transactional
    public List<CompromisoResponse> crear(Long ejecutivoId, String rut, String concepto, Integer monto,
                                          LocalDate vencimiento, Integer cantidad) {
        String empresa = empresaDe(ejecutivoId);
        validarFecha(vencimiento);
        Usuario cliente = buscarCliente(rut);
        int totalCuotas = cantidad == null ? 1 : cantidad;
        if (monto < totalCuotas) throw new ReglaNegocioException("El monto no permite esa cantidad de cuotas");
        String planId = cantidad == null ? null : UUID.randomUUID().toString();
        List<Compromiso> plan = new ArrayList<>();
        for (int indice = 0; indice < totalCuotas; indice++) {
            String numero = cantidad == null ? "" : (indice + 1) + "/" + totalCuotas;
            if (compromisos.existsByUsuarioIdAndEmpresaIgnoreCaseAndConceptoIgnoreCaseAndNumeroCuota(
                    cliente.id(), empresa, concepto.trim(), numero)) {
                throw new ReglaNegocioException("Ya existe un compromiso para este cliente, concepto y cuota");
            }
            Compromiso compromiso = Compromiso.builder()
                    .folio("PF-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT))
                    .usuarioId(cliente.id()).rutUsuario(cliente.rut()).nombreUsuario(cliente.nombre())
                    .empresa(empresa).concepto(concepto.trim()).estado(PENDIENTE)
                    .monto(monto / totalCuotas + (indice < monto % totalCuotas ? 1 : 0))
                    .vencimiento(vencimiento.plusMonths(indice)).numeroCuota(numero).planId(planId)
                    .build();
            plan.add(compromiso);
        }
        compromisos.saveAll(plan).forEach(c -> registrarAccion(c, ejecutivoId, "Registro", null));
        return plan.stream().map(CompromisoResponse::desde).toList();
    }

    @Transactional
    public CompromisoResponse modificar(Long ejecutivoId, String folio, Integer monto, LocalDate vencimiento) {
        String empresa = empresaDe(ejecutivoId);
        validarFecha(vencimiento);
        sincronizarVencidos();
        Compromiso cuota = buscarCuota(folio, empresa);
        if ((cuota.getEstado() != PENDIENTE && cuota.getEstado() != VENCIDO) || cuota.getNumeroCuota().isBlank()) {
            throw new ReglaNegocioException("Solo se pueden modificar cuotas pendientes o vencidas");
        }
        if (cuota.getPlanId() != null) {
            int numero = numeroCuota(cuota);
            boolean fueraDeOrden = compromisos.findByUsuarioIdAndPlanId(cuota.getUsuarioId(), cuota.getPlanId()).stream()
                    .filter(c -> c.getEstado() != ANULADO && !c.getFolio().equals(folio))
                    .anyMatch(c -> numeroCuota(c) < numero ? !c.getVencimiento().isBefore(vencimiento)
                            : !c.getVencimiento().isAfter(vencimiento));
            if (fueraDeOrden) throw new ReglaNegocioException("El vencimiento debe respetar el orden del plan");
        }
        cuota.setMonto(monto);
        cuota.setVencimiento(vencimiento);
        cuota.setEstado(PENDIENTE);
        registrarAccion(cuota, ejecutivoId, "Modificación de cuota", null);
        return CompromisoResponse.desde(cuota);
    }

    @Transactional
    public CompromisoResponse anular(Long ejecutivoId, String folio, String motivo) {
        Compromiso compromiso = buscarCuota(folio, empresaDe(ejecutivoId));
        if (compromiso.getEstado() != PENDIENTE && compromiso.getEstado() != VENCIDO
                && compromiso.getEstado() != EN_REVISION) {
            throw new ReglaNegocioException("El estado del compromiso no permite anularlo");
        }
        compromiso.setEstado(ANULADO);
        registrarAccion(compromiso, ejecutivoId, "Anulación", motivo.trim());
        return CompromisoResponse.desde(compromiso);
    }

    public void validarSesion(Long id, String autorizacion) {
        Identidad identidad = identidad(autorizacion);
        if (!id.equals(identidad.id()) || !"EJECUTIVO".equals(identidad.rolNombre())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere una cuenta ejecutiva");
        }
    }

    @Transactional
    public List<CompromisoResponse> listarParaAgente(String autorizacion) {
        Identidad identidad = identidad(autorizacion);
        if (!"AGENTE".equals(identidad.rolNombre()) || identidad.empresa() == null || identidad.empresa().isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere un agente con empresa asignada");
        }
        sincronizarVencidos();
        return compromisos.findByEmpresaIgnoreCaseOrderByVencimientoAscIdAsc(identidad.empresa()).stream()
                .map(CompromisoResponse::desde).toList();
    }

    private Identidad identidad(String autorizacion) {
        if (autorizacion == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        }
        Identidad identidad;
        try {
            identidad = usuarios.get().uri("/api/usuarios/sesion").header("Authorization", autorizacion)
                    .retrieve().body(Identidad.class);
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo verificar la sesión");
        }
        if (identidad == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        }
        return identidad;
    }

    private record Identidad(Long id, String rolNombre, String empresa) {}

    private String empresaDe(Long id) {
        Usuario usuario;
        try {
            usuario = usuarios.get().uri("/api/usuarios/{id}", id).retrieve().body(Usuario.class);
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No se pudo consultar al ejecutivo");
        }
        if (usuario == null || !"EJECUTIVO".equalsIgnoreCase(usuario.rolNombre())
                || usuario.empresa() == null || usuario.empresa().isBlank()) {
            throw new ReglaNegocioException("El ejecutivo no tiene una empresa asignada");
        }
        return usuario.empresa();
    }

    private Usuario buscarCliente(String rut) {
        Usuario[] coincidencias;
        try {
            coincidencias = usuarios.get().uri(uri -> uri.path("/api/usuarios/buscar").queryParam("texto", rut).build())
                    .retrieve().body(Usuario[].class);
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No se pudo consultar al cliente");
        }
        return Arrays.stream(coincidencias == null ? new Usuario[0] : coincidencias)
                .filter(usuario -> "CLIENTE".equalsIgnoreCase(usuario.rolNombre()) && rut.equalsIgnoreCase(usuario.rut()))
                .findFirst().orElseThrow(() -> new RecursoNoEncontradoException("No existe un cliente con ese RUT"));
    }

    private Compromiso buscarCuota(String folio, String empresa) {
        return compromisos.bloquearPorFolio(folio).filter(c -> empresa.equalsIgnoreCase(c.getEmpresa()))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el compromiso " + folio));
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha.isBefore(LocalDate.now(clock))) throw new ReglaNegocioException("El vencimiento no puede estar en el pasado");
    }

    private void sincronizarVencidos() {
        compromisos.marcarVencidos(LocalDate.now(clock), PENDIENTE, VENCIDO);
    }

    private void registrarAccion(Compromiso c, Long ejecutivoId, String accion, String motivo) {
        auditoria.persist(new AccionEjecutivo(c.getFolio(), ejecutivoId, accion, motivo, LocalDateTime.now(clock)));
    }

    private static int numeroCuota(Compromiso c) {
        return Integer.parseInt(c.getNumeroCuota().split("/", 2)[0]);
    }

    private record Usuario(Long id, String rut, String nombre, String rolNombre, String empresa) {}
}
