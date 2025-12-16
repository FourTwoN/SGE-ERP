package com.erp.mapper;

import com.erp.dto.response.FacturaCompraDetalleResponse;
import com.erp.dto.response.FacturaCompraResponse;
import com.erp.entity.FacturaCompra;
import com.erp.entity.FacturaCompraDetalle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ProveedorMapper.class})
public interface FacturaCompraMapper {

    FacturaCompraResponse toResponse(FacturaCompra facturaCompra);

    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoCodigo", source = "producto.codigo")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    FacturaCompraDetalleResponse toDetalleResponse(FacturaCompraDetalle detalle);

    List<FacturaCompraDetalleResponse> toDetalleResponseList(List<FacturaCompraDetalle> detalles);
}
