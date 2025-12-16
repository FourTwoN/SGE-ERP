package com.erp.mapper;

import com.erp.dto.response.MovimientoStockResponse;
import com.erp.entity.MovimientoStock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovimientoStockMapper {

    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoCodigo", source = "producto.codigo")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    MovimientoStockResponse toResponse(MovimientoStock movimiento);
}
