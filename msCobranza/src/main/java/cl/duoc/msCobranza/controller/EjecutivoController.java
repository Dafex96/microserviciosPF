package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.service.EjecutivoService;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "Datos para crear un compromiso (o un plan de cuotas) a un cliente")
    public record Registro(
            @Schema(description = "RUT del cliente", example = "12.345.678-5") @NotBlank @Size(max = 15) String rut,
            @Schema(description = "Concepto del cobro", example = "Luz") @NotBlank @Size(max = 200) String concepto,
            @Schema(description = "Monto total en pesos chilenos", example = "90000") @NotNull @Positive Integer monto,
            @Schema(description = "Fecha de vencimiento (de la primera cuota si hay varias)", example = "2026-12-20") @NotNull LocalDate vencimiento,
            @Schema(description = "Cantidad de cuotas (1 a 120). Si no se envía se crea un único compromiso sin cuotas", example = "3") @Min(1) @Max(120) Integer cantidad) {}

    @Schema(description = "Nuevos valores de una cuota")
    public record Edicion(
            @Schema(description = "Nuevo monto en pesos chilenos", example = "30000") @NotNull @Positive Integer monto,
            @Schema(description = "Nueva fecha de vencimiento", example = "2026-12-28") @NotNull LocalDate vencimiento) {}

    @Schema(description = "Motivo por el que se anula un compromiso")
    public record Anulacion(
            @Schema(description = "Motivo de la anulación", example = "Cobro duplicado") @NotBlank @Size(max = 500) String motivo) {}
}
