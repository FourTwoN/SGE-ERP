package com.erp.controller;

import com.erp.dto.request.ProductoRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.ProductoResponse;
import com.erp.service.ProductoService;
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

import java.util.List;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestión de productos")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar productos", description = "Obtener listado paginado de productos activos")
    public ResponseEntity<ApiResponse<PageResponse<ProductoResponse>>> findAll(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(productoService.findAll(pageable)));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos", description = "Buscar productos por nombre o código")
    public ResponseEntity<ApiResponse<PageResponse<ProductoResponse>>> search(
            @RequestParam String q,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(productoService.search(q, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto", description = "Obtener un producto por su ID")
    public ResponseEntity<ApiResponse<ProductoResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productoService.findById(id)));
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Productos con stock bajo", description = "Obtener productos con stock por debajo del mínimo")
    public ResponseEntity<ApiResponse<List<ProductoResponse>>> findStockBajo() {
        return ResponseEntity.ok(ApiResponse.success(productoService.findProductosConStockBajo()));
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Crear un nuevo producto")
    public ResponseEntity<ApiResponse<ProductoResponse>> create(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse response = productoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Producto creado exitosamente"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualizar un producto existente")
    public ResponseEntity<ApiResponse<ProductoResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                productoService.update(id, request),
                "Producto actualizado exitosamente"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Desactivar un producto (soft delete)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productoService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Producto eliminado exitosamente"));
    }
}
