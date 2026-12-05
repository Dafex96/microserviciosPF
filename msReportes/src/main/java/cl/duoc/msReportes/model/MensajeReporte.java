package cl.duoc.msReportes.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(indexes = @Index(columnList = "folio, id"))
public class MensajeReporte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String folio;
    @Column(nullable = false, length = 20)
    private String autor;
    @Column(length = 2000)
    private String texto;
    @Column(length = 180)
    private String nombreArchivo;
    @Lob
    @Column(length = 5_242_880)
    private byte[] archivo;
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
