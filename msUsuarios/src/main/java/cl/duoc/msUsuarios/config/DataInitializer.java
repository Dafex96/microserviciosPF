package cl.duoc.msUsuarios.config;

import cl.duoc.msUsuarios.model.Rol;
import cl.duoc.msUsuarios.model.Usuario;
import cl.duoc.msUsuarios.repository.RolRepository;
import cl.duoc.msUsuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "usuarios.datos-prueba", name = "habilitado", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${pagoflex.carla.clave:}")
    private String claveCarla = "";

    @Value("${pagoflex.aguas.ejecutivo.clave:}")
    private String claveEjecutivoAguas = "";

    @Value("${pagoflex.aguas.agente.clave:}")
    private String claveAgenteAguas = "";

    @Value("${pagoflex.cuentas.prueba.ejecutivos.clave:}")
    private String claveEjecutivos = "";

    @Value("${pagoflex.cuentas.prueba.agentes.clave:}")
    private String claveAgentes = "";

    private static final int VERSION_CLAVE_DEMO = 1;

    private static final String EMPRESA_DUOC = "Duoc Uc";
    private static final String EMPRESA_AGUAS = "Aguas Andinas";

    @Override
    public void run(ApplicationArguments args) {
        cargarRol(1L, "CLIENTE");
        cargarRol(2L, "AGENTE");
        cargarRol(3L, "EJECUTIVO");

        cargarUsuario("20.435.214-5", "Sofia Perez", "sofia@gmail.com", "cli123", 1L, null);
        actualizarCorreo("10.625.244-K", "matias@pagoflex.com", "matias@agenteduoc.cl", 2L);
        actualizarCorreo("18.469.639-8", "agente@aguasandinas.example", "lucia@agenteagua.cl", 2L);
        actualizarCorreo("18.469.638-K", "ejecutivo@aguasandinas.example", "miguel@aguasandinas.cl", 3L);
        cargarUsuario("10.625.244-K", "Matias Sanchez", "matias@agenteduoc.cl", "age123", 2L, EMPRESA_DUOC);
        cargarUsuario("18.357.426-4", "Carla", "carla@duocuc.cl", claveCarla, 3L, EMPRESA_DUOC);
        cargarUsuario("18.469.638-K", "Miguel", "miguel@aguasandinas.cl", claveEjecutivoAguas,
                3L, EMPRESA_AGUAS);
        cargarUsuario("18.469.639-8", "Lucía", "lucia@agenteagua.cl", claveAgenteAguas,
                2L, EMPRESA_AGUAS);
    }

    private void actualizarCorreo(String rut, String anterior, String nuevo, Long rolId) {
        if (usuarioRepository.existsByCorreo(nuevo)) {
            return;
        }
        usuarioRepository.findByCorreo(anterior)
                .filter(usuario -> rut.equals(usuario.getRut()) && rolId.equals(usuario.getRolId()))
                .ifPresent(usuario -> {
                    usuario.setCorreo(nuevo);
                    usuarioRepository.save(usuario);
                });
    }

    private void cargarRol(Long id, String nombre) {
        if (!rolRepository.existsById(id)) {
            rolRepository.save(new Rol(id, nombre));
            log.info("Rol de prueba creado: {}", nombre);
        }
    }

    private void cargarUsuario(String rut, String nombre, String correo, String clave, Long rolId, String empresa) {
        String clavePorRol = switch (rolId.intValue()) {
            case 2 -> claveAgentes;
            case 3 -> claveEjecutivos;
            default -> "";
        };
        if (empresa != null) {
            var existente = usuarioRepository.findByCorreo(correo);
            if (existente.isPresent()) {
                Usuario usuario = existente.get();
                if (rut.equals(usuario.getRut()) && rolId.equals(usuario.getRolId())) {
                    boolean sinEmpresa = usuario.getEmpresa() == null || usuario.getEmpresa().isBlank();
                    boolean aplicarClave = !clavePorRol.isBlank()
                            && !Integer.valueOf(VERSION_CLAVE_DEMO).equals(usuario.getVersionClaveDemo());
                    if (sinEmpresa) {
                        usuario.setEmpresa(empresa);
                    }
                    if (aplicarClave) {
                        usuario.setContrasena(passwordEncoder.encode(clavePorRol));
                        usuario.setVersionClaveDemo(VERSION_CLAVE_DEMO);
                    }
                    if (sinEmpresa || aplicarClave) {
                        usuarioRepository.save(usuario);
                    }
                }
                return;
            }
        }
        boolean usarClavePorRol = empresa != null && !clavePorRol.isBlank();
        String claveInicial = usarClavePorRol ? clavePorRol : clave;
        if (claveInicial.isBlank()) {
            return;
        }
        if (usuarioRepository.existsByCorreo(correo) || usuarioRepository.existsByRut(rut)) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .rut(rut)
                .nombre(nombre)
                .correo(correo)
                .contrasena(passwordEncoder.encode(claveInicial))
                .versionClaveDemo(usarClavePorRol ? VERSION_CLAVE_DEMO : null)
                .rolId(rolId)
                .empresa(empresa)
                .build());
        log.info("Usuario de prueba creado: {}", correo);
    }
}
