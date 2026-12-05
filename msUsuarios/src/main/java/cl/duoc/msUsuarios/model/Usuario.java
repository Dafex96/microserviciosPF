package cl.duoc.msUsuarios.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "usuarios")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Usuario registrado en PagoFlex")
public class Usuario {

    @Schema(description = "Id del usuario", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "RUT del usuario. Único (máx. 12)", example = "12.345.678-5")
    @Column(nullable = false, unique = true, length = 12)
    private String rut;

    @Schema(description = "Nombre completo (máx. 100)", example = "Camila Rojas")
    @Column(nullable = false, length = 100)
    private String nombre;

    @Schema(description = "Correo electrónico. Único (máx. 100)", example = "camila@gmail.com")
    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    @Schema(description = "Contraseña guardada con hash; nunca se expone", accessMode = Schema.AccessMode.WRITE_ONLY)
    @Column(nullable = false, length = 100)
    private String contrasena;

    @Schema(description = "Id del rol: 1 CLIENTE, 2 AGENTE, 3 EJECUTIVO", example = "1")
    @Column(name = "rol_id", nullable = false)
    private Long rolId;

    @Schema(description = "Teléfono. Vacío por defecto", example = "+56912345678")
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String telefono = "";

    @Schema(description = "Dirección. Vacía por defecto", example = "Av. Principal 123")
    @Column(nullable = false, length = 150)
    @Builder.Default
    private String direccion = "";

    @Schema(description = "Ciudad. Vacía por defecto", example = "Santiago")
    @Column(nullable = false, length = 80)
    @Builder.Default
    private String ciudad = "";

    @Schema(description = "Empresa asociada al usuario. Opcional", example = "Enel")
    @Column(length = 100)
    private String empresa;

    @Schema(description = "Versión de la clave de demostración asignada por el inicializador de datos. Uso interno")
    private Integer versionClaveDemo;

    @Schema(description = "Foto de perfil en Base64. Opcional")
    @Lob
    @Column(name = "avatar", length = 3_000_000)
    private String avatar;
}
