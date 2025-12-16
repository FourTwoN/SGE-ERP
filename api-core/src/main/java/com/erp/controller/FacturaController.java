package com.erp.controller;

import com.erp.dto.request.FacturaRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.FacturaResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.enums.MedioPago;
import com.erp.service.FacturaService;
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
@RequestMapping("/facturas")
@RequiredArgsConstructor
@Tag(name = "Facturas de Venta", description = "Gestión de facturas de venta")
public class FacturaController {

    private final FacturaService facturaService;

    @GetMapping
    @Operation(summary = "Listar facturas", description = "Obtener listado paginado de facturas")
    public ResponseEntity<ApiResponse<PageResponse<FacturaResponse>>> findAll(
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(facturaService.findAll(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener factura", description = "Obtener una factura por su ID con detalles")
    public ResponseEntity<ApiResponse<FacturaResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(facturaService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Crear factura", description = "Crear una nueva factura en estado BORRADOR")
    public ResponseEntity<ApiResponse<FacturaResponse>> create(@Valid @RequestBody FacturaRequest request) {
        FacturaResponse response = facturaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Factura creada exitosamente"));
    }

    @PostMapping("/{id}/emitir")
    @Operation(summary = "Emitir factura", description = "Emitir factura y descontar stock")
    public ResponseEntity<ApiResponse<FacturaResponse>> emitir(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                facturaService.emitir(id),
                "Factura emitida exitosamente"));
    }

    @PostMapping("/{id}/cobrar")
    @Operation(summary = "Cobrar factura", description = "Registrar el cobro de una factura")
    public ResponseEntity<ApiResponse<FacturaResponse>> cobrar(
            @PathVariable Long id,
            @RequestParam MedioPago medioPago,
            @RequestParam(defaultValue = "CAJA") String cuenta) {
        return ResponseEntity.ok(ApiResponse.success(
                facturaService.cobrar(id, medioPago, cuenta),
                "Factura cobrada exitosamente"));
    }

    @PostMapping("/{id}/anular")
    @Operation(summary = "Anular factura", description = "Anular una factura")
    public ResponseEntity<ApiResponse<FacturaResponse>> anular(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                facturaService.anular(id),
                "Factura anulada exitosamente"));
    }
}
