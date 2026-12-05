package cl.duoc.msReportes.controller;

import cl.duoc.msReportes.dto.*;
import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.service.ReporteService;
import cl.duoc.msReportes.service.ConversacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Problemas reportados sobre compromisos de pago y su gestión")
public class ReporteController {

    private final ReporteService servicio;
    private final ConversacionService conversacion;

    @PostMapping
    @Operation(summary = "Reportar un problema sobre un compromiso",
            description = "El compromiso debe ser del usuario y estar Pendiente o Vencido; queda \"En revisión\" en Cobranza. "
                    + "Hay un solo reporte por compromiso.")
    @ApiResponse(responseCode = "404", description = "No existe el compromiso")
    @ApiResponse(responseCode = "409", description = "El compromiso ya tiene reporte, no es del usuario o no está abierto")
    @ApiResponse(responseCode = "503", description = "El servicio de cobranza no está disponible")
    public ResponseEntity<ReporteResponse> registrar(@Valid @RequestBody ReporteRequest req,
            @RequestHeader(value = "Authorization", required = false) String token) {
        ReporteResponse creado = conversacion.abrir(token, req, new ConversacionService.Entrada(null, null, null));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{folio}").buildAndExpand(creado.folio()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @GetMapping
    @Operation(summary = "Listar reportes",
            description = "Todos, o solo los de un usuario con usuarioId. Se puede filtrar por estado "
                    + "(Pendiente, En proceso, Resuelto). Del más reciente al más antiguo.")
    public List<ReporteResponse> listar(
            @Parameter(description = "Id del usuario") @RequestParam(required = false) Long usuarioId,
            @Parameter(description = "Estado del reporte") @RequestParam(required = false) String estado,
            @RequestHeader(value = "Authorization", required = false) String token) {
        return conversacion.listarReportes(token, usuarioId, EstadoReporte.desde(estado));
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen para el panel del agente", description = "Cantidad de reportes por estado.")
    public ResumenResponse resumen(@RequestHeader(value = "Authorization", required = false) String token) {
        return servicio.resumenEmpresa(conversacion.empresaDeAgente(token));
    }

    @GetMapping("/motivos")
    @Operation(summary = "Motivos disponibles para reportar")
    public List<String> motivos() {
        return servicio.motivos();
    }

    @GetMapping("/{folio}")
    @Operation(summary = "Obtener el reporte de un compromiso")
    @ApiResponse(responseCode = "404", description = "No existe un reporte para ese folio")
    public ReporteResponse obtener(@PathVariable String folio,
            @RequestHeader(value = "Authorization", required = false) String token) {
        return conversacion.obtener(folio, token);
    }

    @RequestMapping(path = "/{folio}/existencia", method = RequestMethod.HEAD)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void comprobarExistencia(@PathVariable String folio) {
        servicio.obtener(folio);
    }

    @PatchMapping("/{folio}/tomar")
    @Operation(summary = "Tomar un reporte", description = "Pasa un reporte Pendiente a En proceso.")
    @ApiResponse(responseCode = "409", description = "El reporte no está Pendiente")
    public ReporteResponse tomar(@PathVariable String folio,
            @RequestHeader(value = "Authorization", required = false) String token) {
        conversacion.exigirAgente(token, folio);
        return servicio.tomar(folio);
    }

    @PatchMapping("/{folio}/resolver")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Resolver un reporte",
            description = "Un reporte En proceso queda Resuelto. El compromiso se reactiva (Pendiente) o se anula en Cobranza.")
    @ApiResponse(responseCode = "409", description = "El reporte no está En proceso")
    @ApiResponse(responseCode = "503", description = "El servicio de cobranza no está disponible")
    public ReporteResponse resolver(@PathVariable String folio, @Valid @RequestBody ResolucionRequest req,
            @RequestHeader(value = "Authorization", required = false) String token) {
        conversacion.exigirAgente(token, folio);
        return servicio.resolver(folio, req);
    }
}
