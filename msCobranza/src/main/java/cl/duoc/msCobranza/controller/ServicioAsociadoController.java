package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.service.ServicioAsociadoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cobranza/servicios")
@RequiredArgsConstructor
public class ServicioAsociadoController {
    private final ServicioAsociadoService servicio;

    @GetMapping
    public List<ServicioAsociadoService.ServicioResponse> listar(@RequestParam Long usuarioId) {
        return servicio.listar(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicioAsociadoService.ServicioResponse registrar(@Valid @RequestBody Registro request) {
        return servicio.registrar(request.usuarioId(), request.nombreEmpresa(), request.rutPagador(), request.alias());
    }

    public record Registro(
            @NotNull @Positive Long usuarioId,
            @NotBlank @Size(max = 120) String nombreEmpresa,
            @NotBlank @Size(max = 15) String rutPagador,
            @NotBlank @Size(max = 200) String alias
    ) {}
}
