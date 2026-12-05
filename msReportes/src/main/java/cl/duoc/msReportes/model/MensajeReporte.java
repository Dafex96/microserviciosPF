package cl.duoc.msReportes.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(indexes = @Index(columnList = "folio, id"))
@Schema(description = "Mensaje de la conversación de un reporte, con un documento adjunto opcional")
public class MensajeReporte {
    @Schema(description = "Id del mensaje", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Schema(description = "Folio del compromiso al que pertenece la conversación", example = "PF-LUZ-001")
    @Column(nullable = false, length = 40)
    private String folio;
    @Schema(description = "Rol de quien escribió el mensaje", example = "CLIENTE")
    @Column(nullable = false, length = 20)
    private String autor;
    @Schema(description = "Texto del mensaje (máx. 2000)", example = "Adjunto la boleta")
    @Column(length = 2000)
    private String texto;
    @Schema(description = "Nombre del documento adjunto (máx. 180)", example = "boleta.pdf")
    @Column(length = 180)
    private String nombreArchivo;
    @Schema(description = "Contenido del documento adjunto (máx. 5 MB)")
    @Lob
    @Column(length = 5_242_880)
    private byte[] archivo;
    @Schema(description = "Fecha y hora del mensaje", example = "2026-11-20T10:15:30")
    @Column(nullable = false)
    private LocalDateTime fecha;

    public MensajeReporte(String folio, String autor, String texto, String nombreArchivo, byte[] archivo,
                          LocalDateTime fecha) {
        this.folio = folio;
        this.autor = autor;
        this.texto = texto;
        this.nombreArchivo = nombreArchivo;
        this.archivo = archivo;
        this.fecha = fecha;
    }
}
