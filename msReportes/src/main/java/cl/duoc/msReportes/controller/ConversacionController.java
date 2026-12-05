package cl.duoc.msReportes.controller;

import cl.duoc.msReportes.dto.ReporteRequest;
import cl.duoc.msReportes.dto.ReporteResponse;
import cl.duoc.msReportes.service.ConversacionService;
import cl.duoc.msReportes.service.ConversacionService.Entrada;
import cl.duoc.msReportes.service.ConversacionService.Hilo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reportes")
public class ConversacionController {
    private final ConversacionService servicio;

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public ReporteResponse abrir(@RequestHeader(value = "Authorization", required = false) String token,
                                 @Valid @RequestBody Apertura solicitud) {
        return servicio.abrir(token, solicitud.reporte(), solicitud.mensaje());
    }

    @GetMapping("/{folio}/mensajes")
    public Hilo listar(@PathVariable String folio,
                       @RequestHeader(value = "Authorization", required = false) String token) {
        return servicio.listar(folio, token);
    }

    @PostMapping("/{folio}/mensajes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void agregar(@PathVariable String folio, @RequestHeader(value = "Authorization", required = false) String token,
                        @Valid @RequestBody Entrada entrada) {
        servicio.agregar(folio, token, entrada);
    }

    @GetMapping("/{folio}/mensajes/{id}/adjunto")
    public ResponseEntity<byte[]> adjunto(@PathVariable String folio, @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        var mensaje = servicio.adjunto(folio, id, token);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(mensaje.getNombreArchivo(), StandardCharsets.UTF_8).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(mensaje.getArchivo());
    }

    @Schema(description = "Reporte junto con su primer mensaje")
    public record Apertura(
            @Schema(description = "Datos del reporte")
            @Valid @NotNull ReporteRequest reporte,
            @Schema(description = "Primer mensaje de la conversación")
            @Valid @NotNull Entrada mensaje) {}
}
