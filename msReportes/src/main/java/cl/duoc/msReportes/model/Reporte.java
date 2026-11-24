package cl.duoc.msReportes.model;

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
public class Reporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, length = 40)
    private String folio;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(length = 120)
    private String empresa;

    @Column(length = 200)
    private String concepto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MotivoReporte motivo;

    @Column(length = 500)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReporte estado;

    @Column(length = 500)
    private String respuesta;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_compromiso", length = 20)
    private ResultadoRevision estadoCompromiso;

    @Column(name = "fecha_reporte", nullable = false, updatable = false)
    private LocalDateTime fechaReporte;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}
