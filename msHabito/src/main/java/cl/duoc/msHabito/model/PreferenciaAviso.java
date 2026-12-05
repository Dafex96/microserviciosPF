package cl.duoc.msHabito.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "preferencias_aviso")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Preferencias de aviso de vencimiento de un usuario (una por usuario)")
public class PreferenciaAviso {

    @Schema(description = "Id interno de la preferencia", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_preferencia")
    private Long id;

    @Schema(description = "Id del usuario. Único", example = "1")
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Schema(description = "Si el usuario recibe avisos de vencimiento. Por defecto true", example = "true")
    @Column(name = "avisos_activos", nullable = false)
    @Builder.Default
    private Boolean avisosActivos = true;

    @Schema(description = "Días de anticipación con que se avisa. Por defecto 3", example = "3")
    @Column(name = "dias_anticipacion", nullable = false)
    @Builder.Default
    private Integer diasAnticipacion = 3;
}
