package com.erp.mapper;

import com.erp.dto.request.ProductoRequest;
import com.erp.dto.response.ProductoResponse;
import com.erp.entity.Producto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductoMapper {

    @Mapping(target = "stockBajo", expression = "java(producto.getStockActual().compareTo(producto.getStockMinimo()) <= 0 && !producto.getEsServicio())")
    ProductoResponse toResponse(Producto producto);

    @Mapping(target = "stockActual", constant = "0")
    @Mapping(target = "activo", constant = "true")
    Producto toEntity(ProductoRequest request);

    void updateEntity(@MappingTarget Producto producto, ProductoRequest request);
}
