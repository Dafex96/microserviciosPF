package cl.duoc.msCobranza.controller;

import cl.duoc.msCobranza.dto.CompromisoResponse;
import cl.duoc.msCobranza.service.EjecutivoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ConsultasAgenteController {
    private final EjecutivoService servicio;

    @GetMapping("/api/cobranza/agente/compromisos")
    public List<CompromisoResponse> listar(
            @RequestHeader(value = "Authorization", required = false) String autorizacion) {
        return servicio.listarParaAgente(autorizacion);
    }
}
