package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.service.EjecutivoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cobranza/ejecutivos/{id}")
@RequiredArgsConstructor
public class EjecutivoController {
    private final EjecutivoService servicio;

    @GetMapping("/compromisos")
    public List<CompromisoResponse> listar(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        servicio.validarSesion(id, autorizacion);
        return servicio.listar(id);
    }

    @GetMapping("/montos-pagados")
    public Map<String, Integer> montosPagados(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        servicio.validarSesion(id, autorizacion);
        return servicio.montosPagados(id);
    }

    @PostMapping("/compromisos")
    @ResponseStatus(HttpStatus.CREATED)
    public List<CompromisoResponse> crear(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacion, @Valid @RequestBody Registro solicitud) {
        servicio.validarSesion(id, autorizacion);
        return servicio.crear(id, solicitud.rut(), solicitud.concepto(), solicitud.monto(),
                solicitud.vencimiento(), solicitud.cantidad());
    }

    @PatchMapping("/compromisos/{folio}/cuota")
    public CompromisoResponse modificar(@PathVariable Long id, @PathVariable String folio,
                                        @RequestHeader(value = "Authorization", required = false) String autorizacion,
                                        @Valid @RequestBody Edicion solicitud) {
        servicio.validarSesion(id, autorizacion);
        return servicio.modificar(id, folio, solicitud.monto(), solicitud.vencimiento());
    }

    @PatchMapping("/compromisos/{folio}/anulacion")
    public CompromisoResponse anular(@PathVariable Long id, @PathVariable String folio,
                                     @RequestHeader(value = "Authorization", required = false) String autorizacion,
                                     @Valid @RequestBody Anulacion solicitud) {
        servicio.validarSesion(id, autorizacion);
        return servicio.anular(id, folio, solicitud.motivo());
    }

    public record Registro(@NotBlank @Size(max = 15) String rut, @NotBlank @Size(max = 200) String concepto,
                           @NotNull @Positive Integer monto, @NotNull LocalDate vencimiento,
                           @Min(1) @Max(120) Integer cantidad) {}
    public record Edicion(@NotNull @Positive Integer monto, @NotNull LocalDate vencimiento) {}
    public record Anulacion(@NotBlank @Size(max = 500) String motivo) {}
}
