package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.service.ServicioAsociadoService;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "Datos para asociar un servicio (empresa) a un usuario")
    public record Registro(
            @Schema(description = "Id del usuario", example = "1") @NotNull @Positive Long usuarioId,
            @Schema(description = "Nombre de la empresa", example = "Enel") @NotBlank @Size(max = 120) String nombreEmpresa,
            @Schema(description = "RUT con el que figura el servicio en la empresa", example = "12.345.678-5") @NotBlank @Size(max = 15) String rutPagador,
            @Schema(description = "Nombre con el que el usuario identifica el servicio", example = "Luz departamento") @NotBlank @Size(max = 200) String alias
    ) {}
}
