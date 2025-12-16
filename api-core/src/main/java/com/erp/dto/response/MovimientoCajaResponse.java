package com.erp.dto.response;

import com.erp.entity.enums.MedioPago;
import com.erp.entity.enums.TipoMovimientoCaja;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCajaResponse {

    private Long id;
    private LocalDate fecha;
    private TipoMovimientoCaja tipo;
    private MedioPago medioPago;
    private BigDecimal monto;
    private String cuenta;
    private String descripcion;
    private String documentoReferencia;
    private Long facturaVentaId;
    private Long facturaCompraId;
    private LocalDateTime createdAt;
}
