package com.erp.controller;

import com.erp.dto.request.ClienteRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.ClienteResponse;
import com.erp.dto.response.PageResponse;
import com.erp.service.ClienteService;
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
@RequestMapping("/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gestión de clientes")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar clientes", description = "Obtener listado paginado de clientes activos")
    public ResponseEntity<ApiResponse<PageResponse<ClienteResponse>>> findAll(
            @PageableDefault(size = 10, sort = "razonSocial", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(clienteService.findAll(pageable)));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar clientes", description = "Buscar clientes por razón social o CUIT")
    public ResponseEntity<ApiResponse<PageResponse<ClienteResponse>>> search(
            @RequestParam String q,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(clienteService.search(q, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente", description = "Obtener un cliente por su ID")
    public ResponseEntity<ApiResponse<ClienteResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(clienteService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Crear cliente", description = "Crear un nuevo cliente")
    public ResponseEntity<ApiResponse<ClienteResponse>> create(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Cliente creado exitosamente"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente", description = "Actualizar un cliente existente")
    public ResponseEntity<ApiResponse<ClienteResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                clienteService.update(id, request),
                "Cliente actualizado exitosamente"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente", description = "Desactivar un cliente (soft delete)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        clienteService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Cliente eliminado exitosamente"));
    }
}
