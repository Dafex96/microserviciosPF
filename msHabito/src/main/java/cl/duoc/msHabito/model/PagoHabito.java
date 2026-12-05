package cl.duoc.msHabito.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "pagos_habito", indexes = @Index(name = "idx_pagos_habito_usuario", columnList = "usuario_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Pago registrado en el historial de hábito de pago de un usuario")
public class PagoHabito {

    @Schema(description = "Id interno del pago de hábito", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago_habito")
    private Long id;

    @Schema(description = "Id del usuario", example = "1")
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Schema(description = "Folio del compromiso pagado. Único", example = "PF-LUZ-001")
    @Column(nullable = false, unique = true, length = 40)
    private String folio;

    @Schema(description = "Empresa a la que se pagó", example = "Enel")
    @Column(nullable = false, length = 120)
    private String empresa;

    @Schema(description = "Concepto del compromiso", example = "Luz")
    @Column(nullable = false, length = 200)
    private String concepto;

    @Schema(description = "Monto pagado en pesos chilenos", example = "28000")
    @Column(nullable = false)
    private Integer monto;

    @Schema(description = "Fecha de vencimiento del compromiso", example = "2026-11-25")
    @Column(nullable = false)
    private LocalDate vencimiento;

    @Schema(description = "Fecha en que se pagó", example = "2026-11-20")
    @Column(name = "fecha_pago", nullable = false)
    private LocalDate fechaPago;

    public boolean puntual() {
        return !fechaPago.isAfter(vencimiento);
    }

    public long diasAnticipacion() {
        return ChronoUnit.DAYS.between(fechaPago, vencimiento);
    }
}
