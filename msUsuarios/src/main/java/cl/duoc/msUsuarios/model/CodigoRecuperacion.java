package cl.duoc.msUsuarios.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "codigos_recuperacion")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Código temporal para recuperar la contraseña")
public class CodigoRecuperacion {

    @Schema(description = "Id interno del código", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Correo del usuario que pidió el código", example = "sofia@gmail.com")
    @Column(nullable = false, length = 100)
    private String correo;

    @Schema(description = "Hash del código; el código original no se guarda", accessMode = Schema.AccessMode.WRITE_ONLY)
    @Column(name = "codigo_hash", nullable = false, length = 100)
    private String codigoHash;

    @Schema(description = "Fecha y hora hasta la que el código es válido", example = "2026-11-20T10:25:30")
    @Column(nullable = false)
    private LocalDateTime expiracion;

    @Schema(description = "Intentos de verificación fallidos. Por defecto 0", example = "0")
    @Column(nullable = false)
    @Builder.Default
    private int intentos = 0;

    @Schema(description = "Si el código ya se usó. Por defecto false", example = "false")
    @Column(nullable = false)
    @Builder.Default
    private boolean usado = false;
}
