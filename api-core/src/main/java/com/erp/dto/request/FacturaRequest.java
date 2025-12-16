package com.erp.dto.request;

import com.erp.entity.enums.TipoFactura;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturaRequest {

    @NotNull(message = "El tipo de factura es obligatorio")
    private TipoFactura tipo;

    @NotNull(message = "El cliente es obligatorio")
    private Long clienteId;

    private LocalDate fecha;

    private LocalDate fechaVencimiento;

    private BigDecimal descuento;

    private String observaciones;

    @NotEmpty(message = "La factura debe tener al menos un detalle")
    @Valid
    private List<FacturaDetalleRequest> detalles;
}
