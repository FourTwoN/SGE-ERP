package com.erp.mapper;

import com.erp.dto.request.ClienteRequest;
import com.erp.dto.response.ClienteResponse;
import com.erp.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    ClienteResponse toResponse(Cliente cliente);

    Cliente toEntity(ClienteRequest request);

    void updateEntity(@MappingTarget Cliente cliente, ClienteRequest request);
}
