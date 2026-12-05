package cl.duoc.msCobranza.service;

import cl.duoc.msCobranza.exception.RecursoNoEncontradoException;
import cl.duoc.msCobranza.exception.ReglaNegocioException;
import cl.duoc.msCobranza.model.ServicioAsociado;
import cl.duoc.msCobranza.repository.ServicioAsociadoRepository;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ServicioAsociadoService {

    private final ServicioAsociadoRepository servicios;
    private final RestClient usuarios;

    public ServicioAsociadoService(ServicioAsociadoRepository servicios,
                                  @Value("${pagoflex.usuarios.url:http://localhost:8080}") String usuariosUrl) {
        this.servicios = servicios;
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
        validarCliente(usuarioId);
        String empresa = nombreCatalogo(nombre);
        ServicioAsociado asociado = new ServicioAsociado(usuarioId, empresa, normalizarEmpresa(empresa),
                formatearRut(claveRut), claveRut, alias.trim());

        try {
            servicios.saveAndFlush(asociado);
        } catch (DataIntegrityViolationException e) {
            throw new ReglaNegocioException("Ya existe un servicio para esta empresa y RUT");
        }

        return ServicioResponse.desde(asociado);
    }

    private void validarCliente(Long id) {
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
    }

    private static String nombreCatalogo(String nombre) {
        String clave = normalizarEmpresa(nombre);
        if (Set.of("duoc", "duocuc").contains(clave.replace(" ", ""))) {
            return "Duoc Uc";
        }
        return switch (clave) {
            case "enel", "luz" -> "Enel";
            case "agua", "aguas andinas" -> "Aguas Andinas";
            case "internet" -> "Internet";
            case "condominio" -> "Condominio";
            default -> nombre.trim();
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

    private record Usuario(String rolNombre) {}

    @Schema(description = "Servicio (empresa) asociado a un usuario")
    public record ServicioResponse(
            @Schema(description = "Id del servicio asociado", example = "1") Long id,
            @Schema(description = "Id del usuario", example = "1") Long usuarioId,
            @Schema(description = "Nombre de la empresa", example = "Enel") String nombreEmpresa,
            @Schema(description = "RUT con el que figura el servicio en la empresa", example = "12.345.678-5") String rutPagador,
            @Schema(description = "Nombre con el que el usuario identifica el servicio", example = "Luz departamento") String alias) {
        static ServicioResponse desde(ServicioAsociado servicio) {
            return new ServicioResponse(servicio.getId(), servicio.getUsuarioId(), servicio.getNombreEmpresa(),
                    servicio.getRutPagador(), servicio.getAlias());
        }
    }
}
