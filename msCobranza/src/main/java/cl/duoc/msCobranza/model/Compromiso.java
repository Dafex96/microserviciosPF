package cl.duoc.msCobranza.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "compromisos", indexes = {
        @Index(name = "idx_compromisos_usuario", columnList = "usuario_id"),
        @Index(name = "idx_compromisos_estado_venc", columnList = "estado, vencimiento")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Compromiso de pago de un usuario con una empresa")
public class Compromiso {

    @Schema(description = "Id interno del compromiso", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_compromiso")
    private Long id;

    @Schema(description = "Identificador único del compromiso. No se puede modificar", example = "PF-LUZ-001")
    @Column(nullable = false, unique = true, length = 40, updatable = false)
    private String folio;

    @Schema(description = "Id del usuario en el microservicio de Usuarios", example = "1")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Schema(description = "RUT del usuario (máx. 15 caracteres)", example = "12.345.678-5")
    @Column(name = "rut_usuario", length = 15)
    private String rutUsuario;

    @Schema(description = "Nombre del usuario (máx. 120 caracteres)", example = "María Pérez")
    @Column(name = "nombre_usuario", length = 120)
    private String nombreUsuario;

    @Schema(description = "Empresa a la que se debe pagar (máx. 120 caracteres)", example = "Enel")
    @Column(nullable = false, length = 120)
    private String empresa;

    @Schema(description = "Concepto del cobro (máx. 200 caracteres)", example = "Luz")
    @Column(nullable = false, length = 200)
    private String concepto;

    @Schema(description = "Monto original en pesos chilenos", example = "28000")
    @Column(nullable = false)
    private Integer monto;

    @Schema(description = "Fecha de vencimiento", example = "2026-11-25")
    @Column(nullable = false)
    private LocalDate vencimiento;

    @Schema(description = "Estado actual del compromiso")
    @Column(nullable = false, length = 20)
    private EstadoCompromiso estado;

    @Schema(description = "Recargo en pesos que se suma al monto cuando el compromiso está Vencido. Por defecto 0", example = "1500")
    @Column(nullable = false)
    @Builder.Default
    private Integer recargo = 0;

    @Schema(description = "Número de cuota con formato n/total. Vacío si no está en cuotas", example = "1/3")
    @Column(name = "numero_cuota", nullable = false, length = 20)
    @Builder.Default
    private String numeroCuota = "";

    @Schema(description = "Identificador del plan de cuotas (UUID). Nulo si no está en cuotas", example = "6f1c2b9e-5a3d-4c1f-8f2a-9b7d3e4a1c20")
    @Column(name = "plan_id", length = 36)
    private String planId;

    @Schema(description = "Si la cuota ya fue aplazada", example = "false")
    @Column
    private Boolean aplazada;

    public int montoAPagar() {
        return monto + (estado == EstadoCompromiso.VENCIDO ? recargo : 0);
    }
}
