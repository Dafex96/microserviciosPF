package cl.duoc.msCobranza.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "acciones_ejecutivo")
@Schema(description = "Registro de una acción realizada por un ejecutivo sobre un compromiso")
public class AccionEjecutivo {
    @Schema(description = "Id interno de la acción", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Folio del compromiso sobre el que se actuó", example = "PF-LUZ-001")
    @Column(nullable = false, length = 40)
    private String folio;

    @Schema(description = "Id del ejecutivo que realizó la acción", example = "5")
    @Column(nullable = false)
    private Long ejecutivoId;

    @Schema(description = "Tipo de acción realizada", allowableValues = {"Registro", "Modificación de cuota", "Anulación"}, example = "Anulación")
    @Column(nullable = false, length = 32)
    private String accion;

    @Schema(description = "Motivo de la acción (máx. 500 caracteres). Opcional", example = "Cobro duplicado")
    @Column(length = 500)
    private String motivo;

    @Schema(description = "Fecha y hora de la acción", example = "2026-11-20T10:15:30")
    @Column(nullable = false)
    private LocalDateTime fecha;

    protected AccionEjecutivo() {}

    public AccionEjecutivo(String folio, Long ejecutivoId, String accion, String motivo, LocalDateTime fecha) {
        this.folio = folio;
        this.ejecutivoId = ejecutivoId;
        this.accion = accion;
        this.motivo = motivo;
        this.fecha = fecha;
    }
}
