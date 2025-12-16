package com.erp.mapper;

import com.erp.dto.request.ProveedorRequest;
import com.erp.dto.response.ProveedorResponse;
import com.erp.entity.Proveedor;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProveedorMapper {

    ProveedorResponse toResponse(Proveedor proveedor);

    Proveedor toEntity(ProveedorRequest request);

    void updateEntity(@MappingTarget Proveedor proveedor, ProveedorRequest request);
}
