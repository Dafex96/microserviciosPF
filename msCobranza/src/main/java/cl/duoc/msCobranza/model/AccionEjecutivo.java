package cl.duoc.msCobranza.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "acciones_ejecutivo")
public class AccionEjecutivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String folio;

    @Column(nullable = false)
    private Long ejecutivoId;

    @Column(nullable = false, length = 32)
    private String accion;

    @Column(length = 500)
    private String motivo;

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
