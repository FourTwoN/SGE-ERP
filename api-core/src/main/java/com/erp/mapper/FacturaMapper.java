package com.erp.mapper;

import com.erp.dto.response.FacturaDetalleResponse;
import com.erp.dto.response.FacturaResponse;
import com.erp.entity.Factura;
import com.erp.entity.FacturaDetalle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ClienteMapper.class})
public interface FacturaMapper {

    @Mapping(target = "numeroCompleto", expression = "java(factura.getNumeroCompleto())")
    FacturaResponse toResponse(Factura factura);

    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoCodigo", source = "producto.codigo")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    FacturaDetalleResponse toDetalleResponse(FacturaDetalle detalle);

    List<FacturaDetalleResponse> toDetalleResponseList(List<FacturaDetalle> detalles);
}
