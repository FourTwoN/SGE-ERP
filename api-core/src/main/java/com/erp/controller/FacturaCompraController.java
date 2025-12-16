package com.erp.controller;

import com.erp.dto.request.FacturaCompraRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.FacturaCompraResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.enums.MedioPago;
import com.erp.service.FacturaCompraService;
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
@RequestMapping("/compras")
@RequiredArgsConstructor
@Tag(name = "Facturas de Compra", description = "Gestión de facturas de compra")
public class FacturaCompraController {

    private final FacturaCompraService facturaCompraService;

    @GetMapping
    @Operation(summary = "Listar facturas de compra", description = "Obtener listado paginado de facturas de compra")
    public ResponseEntity<ApiResponse<PageResponse<FacturaCompraResponse>>> findAll(
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(facturaCompraService.findAll(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener factura de compra", description = "Obtener una factura de compra por su ID")
    public ResponseEntity<ApiResponse<FacturaCompraResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(facturaCompraService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Crear factura de compra", description = "Registrar una nueva factura de compra")
    public ResponseEntity<ApiResponse<FacturaCompraResponse>> create(@Valid @RequestBody FacturaCompraRequest request) {
        FacturaCompraResponse response = facturaCompraService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Factura de compra creada exitosamente"));
    }

    @PostMapping("/{id}/pagar")
    @Operation(summary = "Pagar factura de compra", description = "Registrar el pago de una factura de compra")
    public ResponseEntity<ApiResponse<FacturaCompraResponse>> pagar(
            @PathVariable Long id,
            @RequestParam MedioPago medioPago,
            @RequestParam(defaultValue = "CAJA") String cuenta) {
        return ResponseEntity.ok(ApiResponse.success(
                facturaCompraService.pagar(id, medioPago, cuenta),
                "Factura de compra pagada exitosamente"));
    }

    @PostMapping("/{id}/anular")
    @Operation(summary = "Anular factura de compra", description = "Anular una factura de compra")
    public ResponseEntity<ApiResponse<FacturaCompraResponse>> anular(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                facturaCompraService.anular(id),
                "Factura de compra anulada exitosamente"));
    }
}
