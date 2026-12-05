package cl.duoc.msHabito.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Reconocimiento (insignia) ya otorgado a un usuario. Un mismo reconocimiento se otorga una sola vez. */
@Entity
@Table(name = "reconocimientos", uniqueConstraints =
        @UniqueConstraint(name = "uk_reconocimiento_usuario_codigo", columnNames = {"usuario_id", "codigo"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Reconocimiento (insignia) ya otorgado a un usuario. Se otorga una sola vez por usuario")
public class Reconocimiento {

    @Schema(description = "Id interno del reconocimiento otorgado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reconocimiento")
    private Long id;

    @Schema(description = "Id del usuario", example = "1")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Schema(description = "Código del reconocimiento obtenido")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoReconocimiento codigo;

    @Schema(description = "Fecha y hora en que se otorgó", example = "2026-11-20T10:15:30")
    @Column(name = "fecha_otorgado", nullable = false)
    private LocalDateTime fechaOtorgado;
}
