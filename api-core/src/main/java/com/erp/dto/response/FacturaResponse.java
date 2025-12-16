package com.erp.dto.response;

import com.erp.entity.enums.EstadoFactura;
import com.erp.entity.enums.TipoFactura;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturaResponse {

    private Long id;
    private TipoFactura tipo;
    private String puntoVenta;
    private String numero;
    private String numeroCompleto;
    private LocalDate fecha;
    private LocalDate fechaVencimiento;
    private ClienteResponse cliente;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal subtotalNeto;
    private BigDecimal iva21;
    private BigDecimal iva105;
    private BigDecimal total;
    private EstadoFactura estado;
    private String observaciones;
    private List<FacturaDetalleResponse> detalles;
    private LocalDateTime createdAt;
}
