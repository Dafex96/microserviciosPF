package cl.duoc.msReportes.service;

import cl.duoc.msReportes.dto.MensajeResponse;
import cl.duoc.msReportes.dto.ReporteRequest;
import cl.duoc.msReportes.dto.ReporteResponse;
import cl.duoc.msReportes.exception.ReglaNegocioException;
import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.MensajeReporte;
import cl.duoc.msReportes.repository.MensajeReporteRepository;
import cl.duoc.msReportes.repository.ReporteRepository;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
public class ConversacionService {
    private static final int MAX_ARCHIVO = 5 * 1024 * 1024;
    private final RestClient usuarios;
    private final ReporteService servicio;
    private final ReporteRepository reportes;
    private final MensajeReporteRepository mensajes;
    private final Clock clock;

    public ConversacionService(ReporteService servicio, ReporteRepository reportes, MensajeReporteRepository mensajes,
                               Clock clock, @Value("${pagoflex.usuarios.url:http://localhost:8080}") String usuariosUrl) {
        this.servicio = servicio;
        this.reportes = reportes;
        this.mensajes = mensajes;
        this.clock = clock;
        usuarios = RestClient.builder().baseUrl(usuariosUrl).build();
    }

    @Transactional
    public ReporteResponse abrir(String token, ReporteRequest solicitud, Entrada entrada) {
        Identidad identidad = identidad(token);
        if (!"CLIENTE".equals(identidad.rolNombre()) || !identidad.id().equals(solicitud.usuarioId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        MensajeReporte mensaje = preparar(solicitud.folio().trim(), identidad, entrada);
        if (mensaje.getTexto() != null || mensaje.getArchivo() != null) {
            mensajes.saveAndFlush(mensaje);
        }
        return servicio.registrar(solicitud);
    }

    @Transactional(readOnly = true)
    public Hilo listar(String folio, String token) {
        ReporteResponse reporte = obtener(folio, token);
        return new Hilo(reporte.estado(), reporte.comentario(), reporte.respuesta(), mensajes.historial(folio));
    }

    @Transactional
    public void agregar(String folio, String token, Entrada entrada) {
        Identidad identidad = identidad(token);
        var reporte = reportes.bloquearPorFolio(folio)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        autorizar(ReporteResponse.desde(reporte), identidad);
        if (reporte.getEstado() == EstadoReporte.RESUELTO) {
            throw new ReglaNegocioException("El reporte ya está resuelto");
        }
        MensajeReporte mensaje = preparar(folio, identidad, entrada);
        if (mensaje.getTexto() == null && mensaje.getArchivo() == null) {
            throw new IllegalArgumentException("Escribe un mensaje o adjunta un documento");
        }
        if ("AGENTE".equals(identidad.rolNombre())) {
            reporte.setEstado(EstadoReporte.EN_PROCESO);
        }
        reporte.setFechaActualizacion(LocalDateTime.now(clock));
        mensajes.save(mensaje);
    }

    @Transactional(readOnly = true)
    public MensajeReporte adjunto(String folio, Long id, String token) {
        obtener(folio, token);
        return mensajes.findByIdAndFolio(id, folio)
                .filter(mensaje -> mensaje.getNombreArchivo() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private MensajeReporte preparar(String folio, Identidad identidad, Entrada entrada) {
        String texto = entrada.texto() == null || entrada.texto().isBlank() ? null : entrada.texto().trim();
        String nombre = entrada.nombreArchivo();
        byte[] archivo = null;
        if (entrada.archivoBase64() != null) {
            if (nombre == null || nombre.isBlank() || nombre.indexOf('/') >= 0 || nombre.indexOf('\\') >= 0
                    || nombre.chars().anyMatch(Character::isISOControl)
                    || entrada.archivoBase64().length() > ((MAX_ARCHIVO + 2) / 3) * 4) {
                throw new IllegalArgumentException("Adjunta un documento de hasta 5 MB con un nombre válido");
            }
            archivo = Base64.getDecoder().decode(entrada.archivoBase64());
            if (archivo.length == 0 || archivo.length > MAX_ARCHIVO) {
                throw new IllegalArgumentException("Adjunta un documento de hasta 5 MB");
            }
        }
        return new MensajeReporte(folio, identidad.rolNombre(), texto, archivo == null ? null : nombre,
                archivo, LocalDateTime.now(clock));
    }

    public List<ReporteResponse> listarReportes(String token, Long solicitado, EstadoReporte estado) {
        Identidad identidad = identidad(token);
        if ("AGENTE".equals(identidad.rolNombre())) {
            return servicio.listarEmpresa(empresaDeAgente(identidad), solicitado, estado);
        }
        if ("CLIENTE".equals(identidad.rolNombre()) && (solicitado == null || solicitado.equals(identidad.id()))) {
            return servicio.listar(identidad.id(), estado);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public String empresaDeAgente(String token) {
        return empresaDeAgente(identidad(token));
    }

    public void exigirAgente(String token, String folio) {
        Identidad identidad = identidad(token);
        empresaDeAgente(identidad);
        autorizar(servicio.obtener(folio), identidad);
    }

    private String empresaDeAgente(Identidad identidad) {
        if (!"AGENTE".equals(identidad.rolNombre()) || identidad.empresa() == null || identidad.empresa().isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere un agente con empresa asignada");
        }
        return identidad.empresa();
    }

    public ReporteResponse obtener(String folio, String token) {
        Identidad identidad = identidad(token);
        ReporteResponse reporte = servicio.obtener(folio);
        autorizar(reporte, identidad);
        return reporte;
    }

    private void autorizar(ReporteResponse reporte, Identidad identidad) {
        if (("AGENTE".equals(identidad.rolNombre()) && reporte.empresa().equalsIgnoreCase(identidad.empresa()))
                || ("CLIENTE".equals(identidad.rolNombre()) && reporte.usuarioId().equals(identidad.id()))) {
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private Identidad identidad(String token) {
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        }
        try {
            Identidad identidad = usuarios.get().uri("/api/usuarios/sesion").header("Authorization", token)
                    .retrieve().body(Identidad.class);
            if (identidad == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            return identidad;
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo verificar la sesión");
        }
    }

    public record Identidad(Long id, String rolNombre, String empresa) {}
    @Schema(description = "Mensaje que se envía a la conversación de un reporte")
    public record Entrada(
            @Schema(description = "Texto del mensaje (máx. 2000)", example = "Adjunto la boleta")
            @jakarta.validation.constraints.Size(max = 2000) String texto,
            @Schema(description = "Nombre del documento adjunto (máx. 180). Obligatorio si se envía archivo", example = "boleta.pdf")
            @jakarta.validation.constraints.Size(max = 180) String nombreArchivo,
            @Schema(description = "Documento en Base64, de hasta 5 MB")
            String archivoBase64) {}
    @Schema(description = "Conversación completa de un reporte")
    public record Hilo(
            @Schema(description = "Estado del reporte")
            EstadoReporte estado,
            @Schema(description = "Comentario original del usuario. Puede ser nulo", example = "El cobro incluye una multa")
            String comentario,
            @Schema(description = "Respuesta dada al usuario. Nula mientras no se resuelve")
            String respuesta,
            @Schema(description = "Mensajes en orden cronológico")
            List<MensajeResponse> mensajes) {}
}
