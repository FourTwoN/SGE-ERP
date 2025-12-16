package com.erp.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturaCompraRequest {

    @NotBlank(message = "El tipo de comprobante es obligatorio")
    private String tipoComprobante;

    @NotBlank(message = "El número es obligatorio")
    private String numero;

    @NotNull(message = "El proveedor es obligatorio")
    private Long proveedorId;

    private LocalDate fecha;

    private LocalDate fechaVencimiento;

    @NotEmpty(message = "La factura debe tener al menos un detalle")
    @Valid
    private List<FacturaCompraDetalleRequest> detalles;
}
