package cl.duoc.msReportes.dto;

public record ResumenResponse(
        long total,
        long pendientes,
        long enProceso,
        long resueltos
) {
}
