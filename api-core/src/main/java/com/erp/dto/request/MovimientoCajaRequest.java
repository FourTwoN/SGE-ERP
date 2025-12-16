package com.erp.dto.request;

import com.erp.entity.enums.MedioPago;
import com.erp.entity.enums.TipoMovimientoCaja;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCajaRequest {

    private LocalDate fecha;

    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimientoCaja tipo;

    @NotNull(message = "El medio de pago es obligatorio")
    private MedioPago medioPago;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    @NotBlank(message = "La cuenta es obligatoria")
    private String cuenta;

    private String descripcion;

    private String documentoReferencia;

    private Long facturaVentaId;

    private Long facturaCompraId;
}
