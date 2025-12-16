package com.erp.dto.response;

import com.erp.entity.enums.UnidadMedida;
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
public class ProductoResponse {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private BigDecimal precioVenta;
    private BigDecimal precioCosto;
    private BigDecimal stockActual;
    private BigDecimal stockMinimo;
    private UnidadMedida unidadMedida;
    private Boolean esServicio;
    private Boolean activo;
    private Boolean stockBajo;
    private LocalDateTime createdAt;
}
