package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.service.CuotasService;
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

    public record Plan(@NotNull @Positive Long usuarioId, @NotNull @Min(2) @Max(12) Integer cantidad) {}
    public record Aplazamiento(@NotNull @Positive Long usuarioId) {}
}
