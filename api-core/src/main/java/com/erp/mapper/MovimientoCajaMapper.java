package com.erp.mapper;

import com.erp.dto.response.MovimientoCajaResponse;
import com.erp.entity.MovimientoCaja;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovimientoCajaMapper {

    @Mapping(target = "facturaVentaId", source = "facturaVenta.id")
    @Mapping(target = "facturaCompraId", source = "facturaCompra.id")
    MovimientoCajaResponse toResponse(MovimientoCaja movimiento);
}
