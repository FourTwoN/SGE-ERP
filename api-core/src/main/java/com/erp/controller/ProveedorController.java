package com.erp.controller;

import com.erp.dto.request.ProveedorRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.ProveedorResponse;
import com.erp.service.ProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/proveedores")
@RequiredArgsConstructor
@Tag(name = "Proveedores", description = "Gestión de proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    @GetMapping
    @Operation(summary = "Listar proveedores", description = "Obtener listado paginado de proveedores activos")
    public ResponseEntity<ApiResponse<PageResponse<ProveedorResponse>>> findAll(
            @PageableDefault(size = 10, sort = "razonSocial", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(proveedorService.findAll(pageable)));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar proveedores", description = "Buscar proveedores por razón social o CUIT")
    public ResponseEntity<ApiResponse<PageResponse<ProveedorResponse>>> search(
            @RequestParam String q,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(proveedorService.search(q, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener proveedor", description = "Obtener un proveedor por su ID")
    public ResponseEntity<ApiResponse<ProveedorResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(proveedorService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Crear proveedor", description = "Crear un nuevo proveedor")
    public ResponseEntity<ApiResponse<ProveedorResponse>> create(@Valid @RequestBody ProveedorRequest request) {
        ProveedorResponse response = proveedorService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Proveedor creado exitosamente"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar proveedor", description = "Actualizar un proveedor existente")
    public ResponseEntity<ApiResponse<ProveedorResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                proveedorService.update(id, request),
                "Proveedor actualizado exitosamente"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar proveedor", description = "Desactivar un proveedor (soft delete)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        proveedorService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Proveedor eliminado exitosamente"));
    }
}
