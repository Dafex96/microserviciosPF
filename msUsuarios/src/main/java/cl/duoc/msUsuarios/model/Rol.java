package cl.duoc.msUsuarios.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Rol de un usuario")
public class Rol {

    @Schema(description = "Id del rol: 1 CLIENTE, 2 AGENTE, 3 EJECUTIVO", example = "1")
    @Id
    private Long id;

    @Schema(description = "Nombre del rol. Único (máx. 30)", example = "CLIENTE")
    @Column(nullable = false, unique = true, length = 30)
    private String nombre;
}
