package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.service.CuotasService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cobranza/compromisos/{folio}/cuotas")
@RequiredArgsConstructor
public class CuotasController {
    private final CuotasService servicio;

    @PostMapping
    public List<CompromisoResponse> crear(@PathVariable String folio, @Valid @RequestBody Plan solicitud) {
        return servicio.crear(folio, solicitud.usuarioId(), solicitud.cantidad());
    }

    @PostMapping("/aplazamiento")
    public List<CompromisoResponse> aplazar(@PathVariable String folio, @Valid @RequestBody Aplazamiento solicitud) {
        return servicio.aplazar(folio, solicitud.usuarioId());
    }

    @Schema(description = "Solicitud para dividir un compromiso en cuotas")
    public record Plan(
            @Schema(description = "Id del usuario dueño del compromiso", example = "1") @NotNull @Positive Long usuarioId,
            @Schema(description = "Cantidad de cuotas (2 a 12)", example = "3") @NotNull @Min(2) @Max(12) Integer cantidad) {}

    @Schema(description = "Solicitud para aplazar una cuota")
    public record Aplazamiento(
            @Schema(description = "Id del usuario dueño del compromiso", example = "1") @NotNull @Positive Long usuarioId) {}
}
