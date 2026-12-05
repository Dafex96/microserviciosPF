package cl.duoc.msUsuarios.service;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class Sesiones {
    private record Sesion(Long usuarioId, Instant vence) {}
    private final ConcurrentHashMap<String, Sesion> activas = new ConcurrentHashMap<>();

    public String crear(Long usuarioId) {
        Instant ahora = Instant.now();
        activas.values().removeIf(sesion -> !sesion.vence().isAfter(ahora));
        String token = UUID.randomUUID().toString();
        activas.put(token, new Sesion(usuarioId, ahora.plus(Duration.ofHours(24))));
        return token;
    }

    public Long verificar(String autorizacion) {
        Sesion sesion = autorizacion == null || !autorizacion.startsWith("Bearer ")
                ? null : activas.get(autorizacion.substring(7));
        if (sesion == null || !sesion.vence().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vuelve a iniciar sesión");
        }
        return sesion.usuarioId();
    }
}
