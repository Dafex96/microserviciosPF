package cl.duoc.msCobranza.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "servicios_asociados", uniqueConstraints =
        @UniqueConstraint(columnNames = {"usuario_id", "empresa_clave", "rut_clave"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Schema(description = "Servicio (empresa) asociado a un usuario")
public class ServicioAsociado {
    @Schema(description = "Id del servicio asociado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Id del usuario", example = "1")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Schema(description = "Nombre de la empresa", example = "Enel")
    @Column(nullable = false, length = 120)
    private String nombreEmpresa;

    @Schema(description = "Nombre de la empresa normalizado, usado para evitar duplicados", example = "enel")
    @Column(name = "empresa_clave", nullable = false, length = 120)
    private String empresaClave;

    @Schema(description = "RUT con el que figura el servicio en la empresa", example = "12.345.678-5")
    @Column(nullable = false, length = 15)
    private String rutPagador;

    @Schema(description = "RUT normalizado, usado para evitar duplicados", example = "123456785")
    @Column(name = "rut_clave", nullable = false, length = 15)
    private String rutClave;

    @Schema(description = "Nombre con el que el usuario identifica el servicio", example = "Luz departamento")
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
