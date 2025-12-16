package com.erp.dto.response;

import com.erp.entity.enums.TipoMovimientoStock;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoStockResponse {

    private Long id;
    private Long productoId;
    private String productoCodigo;
    private String productoNombre;
    private TipoMovimientoStock tipo;
    private BigDecimal cantidad;
    private BigDecimal stockAnterior;
    private BigDecimal stockPosterior;
    private String documentoReferencia;
    private String motivo;
    private LocalDateTime fecha;
}
