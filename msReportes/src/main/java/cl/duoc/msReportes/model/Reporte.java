package cl.duoc.msReportes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reportes", indexes = {
        @Index(name = "idx_reportes_usuario", columnList = "usuario_id"),
        @Index(name = "idx_reportes_estado", columnList = "estado")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Reporte de un usuario sobre un compromiso de pago")
public class Reporte {

    @Schema(description = "Id interno del reporte", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Long id;

    @Schema(description = "Folio del compromiso reportado. Único, no se puede modificar", example = "PF-LUZ-001")
    @Column(nullable = false, unique = true, updatable = false, length = 40)
    private String folio;

    @Schema(description = "Id del usuario que reportó. No se puede modificar", example = "1")
    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Schema(description = "Empresa del compromiso (máx. 120)", example = "Enel")
    @Column(length = 120)
    private String empresa;

    @Schema(description = "Concepto del compromiso (máx. 200)", example = "Luz")
    @Column(length = 200)
    private String concepto;

    @Schema(description = "Motivo del reporte")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MotivoReporte motivo;

    @Schema(description = "Comentario del usuario (máx. 500)", example = "El cobro incluye una multa")
    @Column(length = 500)
    private String comentario;

    @Schema(description = "Estado de la gestión del reporte")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReporte estado;

    @Schema(description = "Respuesta dada al usuario (máx. 500)", example = "Verificamos tu reporte y el cobro es correcto.")
    @Column(length = 500)
    private String respuesta;

    @Schema(description = "Estado en que quedó el compromiso al resolver el reporte")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_compromiso", length = 20)
    private ResultadoRevision estadoCompromiso;

    @Schema(description = "Fecha y hora de creación. No se puede modificar", example = "2026-11-20T10:15:30")
    @Column(name = "fecha_reporte", nullable = false, updatable = false)
    private LocalDateTime fechaReporte;

    @Schema(description = "Fecha y hora de la última actualización", example = "2026-11-21T09:00:00")
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}
