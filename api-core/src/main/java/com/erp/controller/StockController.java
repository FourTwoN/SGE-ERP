package com.erp.controller;

import com.erp.dto.request.MovimientoStockRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.MovimientoStockResponse;
import com.erp.dto.response.PageResponse;
import com.erp.service.StockService;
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
@RequestMapping("/stock")
@RequiredArgsConstructor
@Tag(name = "Stock", description = "Gestión de movimientos de stock")
public class StockController {

    private final StockService stockService;

    @GetMapping("/movimientos")
    @Operation(summary = "Listar movimientos", description = "Obtener listado paginado de movimientos de stock")
    public ResponseEntity<ApiResponse<PageResponse<MovimientoStockResponse>>> findAllMovimientos(
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(stockService.findAllMovimientos(pageable)));
    }

    @GetMapping("/movimientos/producto/{productoId}")
    @Operation(summary = "Movimientos por producto", description = "Obtener movimientos de stock de un producto")
    public ResponseEntity<ApiResponse<List<MovimientoStockResponse>>> findMovimientosByProducto(
            @PathVariable Long productoId) {
        return ResponseEntity.ok(ApiResponse.success(stockService.findMovimientosByProducto(productoId)));
    }

    @PostMapping("/movimientos")
    @Operation(summary = "Registrar movimiento", description = "Registrar un nuevo movimiento de stock (ajuste)")
    public ResponseEntity<ApiResponse<MovimientoStockResponse>> registrarMovimiento(
            @Valid @RequestBody MovimientoStockRequest request) {
        MovimientoStockResponse response = stockService.registrarMovimiento(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Movimiento de stock registrado exitosamente"));
    }
}
