package com.erp.dto.response;

import com.erp.entity.enums.EstadoFactura;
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
public class FacturaCompraResponse {

    private Long id;
    private String tipoComprobante;
    private String numero;
    private LocalDate fecha;
    private LocalDate fechaVencimiento;
    private ProveedorResponse proveedor;
    private BigDecimal subtotal;
    private BigDecimal iva;
    private BigDecimal total;
    private EstadoFactura estado;
    private List<FacturaCompraDetalleResponse> detalles;
    private LocalDateTime createdAt;
}
