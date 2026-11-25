package cl.duoc.msCobranza.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "servicios_asociados", uniqueConstraints =
        @UniqueConstraint(columnNames = {"usuario_id", "empresa_clave", "rut_clave"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServicioAsociado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 120)
    private String nombreEmpresa;

    @Column(name = "empresa_clave", nullable = false, length = 120)
    private String empresaClave;

    @Column(nullable = false, length = 15)
    private String rutPagador;

    @Column(name = "rut_clave", nullable = false, length = 15)
    private String rutClave;

    @Column(nullable = false, length = 200)
    private String alias;

    public ServicioAsociado(Long usuarioId, String empresa, String empresaClave, String rut, String rutClave, String alias) {
        this.usuarioId = usuarioId;
        this.nombreEmpresa = empresa;
        this.empresaClave = empresaClave;
        this.rutPagador = rut;
        this.rutClave = rutClave;
        this.alias = alias;
    }
}
