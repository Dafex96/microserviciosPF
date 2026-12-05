package cl.duoc.msReportes.dto;

import java.time.LocalDateTime;

public record MensajeResponse(Long id, String autor, String texto, String nombreArchivo, LocalDateTime fecha) {}
