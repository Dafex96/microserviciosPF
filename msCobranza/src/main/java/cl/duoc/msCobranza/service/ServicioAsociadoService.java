package cl.duoc.msCobranza.service;

import cl.duoc.msCobranza.dto.CompromisoRequest;
import cl.duoc.msCobranza.exception.RecursoNoEncontradoException;
import cl.duoc.msCobranza.exception.ReglaNegocioException;
import cl.duoc.msCobranza.model.ServicioAsociado;
import cl.duoc.msCobranza.repository.ServicioAsociadoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ServicioAsociadoService {
    private static final Set<String> ESTADOS_ABIERTOS = Set.of("Pendiente", "Vencido", "En revisión");

    private final ServicioAsociadoRepository servicios;
    private final CobranzaService cobranza;
    private final RestClient usuarios;
    private final Clock clock;

    public ServicioAsociadoService(ServicioAsociadoRepository servicios, CobranzaService cobranza, Clock clock,
                                  @Value("${pagoflex.usuarios.url:http://localhost:8080}") String usuariosUrl) {
        this.servicios = servicios;
        this.cobranza = cobranza;
        this.clock = clock;
        this.usuarios = RestClient.builder().baseUrl(usuariosUrl).build();
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listar(Long usuarioId) {
        return servicios.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(ServicioResponse::desde).toList();
    }

    @Transactional
    public ServicioResponse registrar(Long usuarioId, String nombre, String rut, String alias) {
        String claveRut = normalizarRut(rut);
        validarRut(claveRut);
        Usuario usuario = buscarCliente(usuarioId);
        Empresa empresa = catalogo(nombre);
        ServicioAsociado asociado = new ServicioAsociado(usuarioId, empresa.nombre(), normalizarEmpresa(empresa.nombre()),
                formatearRut(claveRut), claveRut, alias.trim());

        try {
            servicios.saveAndFlush(asociado);
        } catch (DataIntegrityViolationException e) {
            throw new ReglaNegocioException("Ya existe un servicio para esta empresa y RUT");
        }

        if (empresa.monto() > 0 && !tieneCobro(usuarioId, usuario, empresa, claveRut)) {
            cobranza.crear(new CompromisoRequest("SERV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT),
                    usuarioId, usuario.rut(), usuario.nombre(), empresa.nombre(), alias.trim(), empresa.monto(),
                    LocalDate.now(clock).plusDays(30), null, null));
        }
        return ServicioResponse.desde(asociado);
    }

    private boolean tieneCobro(Long id, Usuario usuario, Empresa empresa, String rut) {
        return normalizarRut(usuario.rut()).equals(rut) && cobranza.listar(id, null).stream().anyMatch(compromiso ->
                compromiso.empresa().equalsIgnoreCase(empresa.nombre())
                        && ESTADOS_ABIERTOS.contains(compromiso.estado().getEtiqueta()));
    }

    private Usuario buscarCliente(Long id) {
        Usuario usuario;
        try {
            usuario = usuarios.get().uri("/api/usuarios/{id}", id).retrieve().body(Usuario.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new RecursoNoEncontradoException("No existe el usuario " + id);
            }
            throw new ReglaNegocioException("No se pudo consultar al usuario");
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No se pudo consultar al usuario");
        }
        if (usuario == null || !"CLIENTE".equalsIgnoreCase(usuario.rolNombre())) {
            throw new ReglaNegocioException("Solo los clientes pueden asociar servicios");
        }
        return usuario;
    }

    private static Empresa catalogo(String nombre) {
        String clave = normalizarEmpresa(nombre);
        if (Set.of("duoc", "duocuc").contains(clave.replace(" ", ""))) {
            return new Empresa("Duoc Uc", 0);
        }
        return switch (clave) {
            case "enel", "luz" -> new Empresa("Enel", 28_000);
            case "agua", "aguas andinas" -> new Empresa("Aguas Andinas", 35_000);
            case "internet" -> new Empresa("Internet", 23_000);
            case "condominio" -> new Empresa("Condominio", 45_000);
            default -> new Empresa(nombre.trim(), 30_000);
        };
    }

    private static String normalizarEmpresa(String nombre) {
        return Normalizer.normalize(nombre.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("\\s+", " ");
    }

    private static String normalizarRut(String rut) {
        return rut.replaceAll("[.\\-\\s]", "").toUpperCase(Locale.ROOT);
    }

    private static void validarRut(String rut) {
        if (!rut.matches("[0-9]{7,8}[0-9K]")) {
            throw new ReglaNegocioException("RUT del pagador inválido");
        }
        int suma = 0;
        int factor = 2;
        for (int i = rut.length() - 2; i >= 0; i--) {
            suma += Character.digit(rut.charAt(i), 10) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int digito = (11 - suma % 11) % 11;
        if (rut.charAt(rut.length() - 1) != (digito == 10 ? 'K' : '0' + digito)) {
            throw new ReglaNegocioException("RUT del pagador inválido");
        }
    }

    private static String formatearRut(String rut) {
        String cuerpo = rut.substring(0, rut.length() - 1).replaceAll("(\\d)(?=(\\d{3})+$)", "$1.");
        return cuerpo + "-" + rut.charAt(rut.length() - 1);
    }

    private record Empresa(String nombre, int monto) {}
    private record Usuario(String rut, String nombre, String rolNombre) {}

    public record ServicioResponse(Long id, Long usuarioId, String nombreEmpresa, String rutPagador, String alias) {
        static ServicioResponse desde(ServicioAsociado servicio) {
            return new ServicioResponse(servicio.getId(), servicio.getUsuarioId(), servicio.getNombreEmpresa(),
                    servicio.getRutPagador(), servicio.getAlias());
        }
    }
}
