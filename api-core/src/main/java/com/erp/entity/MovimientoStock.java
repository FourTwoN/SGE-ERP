package com.erp.entity;

import com.erp.entity.enums.TipoMovimientoStock;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimientoStock tipo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "stock_anterior", nullable = false, precision = 15, scale = 2)
    private BigDecimal stockAnterior;

    @Column(name = "stock_posterior", nullable = false, precision = 15, scale = 2)
    private BigDecimal stockPosterior;

    @Column(name = "documento_referencia")
    private String documentoReferencia;

    private String motivo;

    @Column(nullable = false)
    private LocalDateTime fecha;
}
