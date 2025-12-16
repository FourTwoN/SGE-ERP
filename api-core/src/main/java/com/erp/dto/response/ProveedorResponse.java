package com.erp.dto.response;

import com.erp.entity.enums.CondicionIva;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorResponse {

    private Long id;
    private String razonSocial;
    private String cuit;
    private String direccion;
    private String telefono;
    private String email;
    private CondicionIva condicionIva;
    private Boolean activo;
    private LocalDateTime createdAt;
}
