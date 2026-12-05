package cl.duoc.msCobranza.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Pago confirmado de un compromiso. Sus datos no se pueden modificar una vez creado")
public class Pago {

    @Schema(description = "Id interno del pago", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Long id;

    @Schema(description = "Número correlativo del comprobante", example = "CPR-000001")
    @Column(name = "numero_comprobante", unique = true, length = 20)
    private String numeroComprobante;

    @Schema(description = "Folio del compromiso pagado", example = "PF-LUZ-001")
    @Column(nullable = false, unique = true, updatable = false, length = 40)
    private String folio;

    @Schema(description = "Empresa a la que se pagó", example = "Enel")
    @Column(nullable = false, updatable = false, length = 120)
    private String empresa;

    @Schema(description = "Concepto del compromiso", example = "Luz")
    @Column(nullable = false, updatable = false, length = 200)
    private String concepto;

    @Schema(description = "Monto pagado en pesos chilenos (incluye recargo si estaba vencido)", example = "28000")
    @Column(name = "monto_pagado", nullable = false, updatable = false)
    private Integer montoPagado;

    @Schema(description = "Fecha y hora en que se confirmó el pago", example = "2026-11-20T10:15:30")
    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private LocalDateTime fechaHora;

    @Schema(description = "Canal desde el que se pagó", example = "App")
    @Column(nullable = false, updatable = false, length = 30)
    private String canal;

    @Schema(description = "Medio de pago utilizado", example = "Tarjeta de débito")
    @Column(name = "medio_pago", nullable = false, updatable = false, length = 50)
    private String medioPago;
}
