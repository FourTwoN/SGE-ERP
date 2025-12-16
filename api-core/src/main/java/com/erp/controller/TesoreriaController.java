package com.erp.controller;

import com.erp.dto.request.MovimientoCajaRequest;
import com.erp.dto.response.ApiResponse;
import com.erp.dto.response.MovimientoCajaResponse;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.SaldoCuentaResponse;
import com.erp.service.TesoreriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/tesoreria")
@RequiredArgsConstructor
@Tag(name = "Tesorería", description = "Gestión de movimientos de caja")
public class TesoreriaController {

    private final TesoreriaService tesoreriaService;

    @GetMapping("/movimientos")
    @Operation(summary = "Listar movimientos", description = "Obtener listado paginado de movimientos de caja")
    public ResponseEntity<ApiResponse<PageResponse<MovimientoCajaResponse>>> findAllMovimientos(
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(tesoreriaService.findAllMovimientos(pageable)));
    }

    @GetMapping("/movimientos/cuenta/{cuenta}")
    @Operation(summary = "Movimientos por cuenta", description = "Obtener movimientos de una cuenta específica")
    public ResponseEntity<ApiResponse<List<MovimientoCajaResponse>>> findMovimientosByCuenta(
            @PathVariable String cuenta) {
        return ResponseEntity.ok(ApiResponse.success(tesoreriaService.findMovimientosByCuenta(cuenta)));
    }

    @GetMapping("/movimientos/fecha")
    @Operation(summary = "Movimientos por fecha", description = "Obtener movimientos en un rango de fechas")
    public ResponseEntity<ApiResponse<List<MovimientoCajaResponse>>> findMovimientosByFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(ApiResponse.success(tesoreriaService.findMovimientosByFecha(desde, hasta)));
    }

    @GetMapping("/saldos")
    @Operation(summary = "Saldos por cuenta", description = "Obtener saldos de todas las cuentas")
    public ResponseEntity<ApiResponse<List<SaldoCuentaResponse>>> getSaldosPorCuenta() {
        return ResponseEntity.ok(ApiResponse.success(tesoreriaService.getSaldosPorCuenta()));
    }

    @GetMapping("/saldos/{cuenta}")
    @Operation(summary = "Saldo de cuenta", description = "Obtener saldo de una cuenta específica")
    public ResponseEntity<ApiResponse<BigDecimal>> getSaldoCuenta(@PathVariable String cuenta) {
        return ResponseEntity.ok(ApiResponse.success(tesoreriaService.getSaldoCuenta(cuenta)));
    }

    @PostMapping("/movimientos")
    @Operation(summary = "Registrar movimiento", description = "Registrar un nuevo movimiento de caja")
    public ResponseEntity<ApiResponse<MovimientoCajaResponse>> registrarMovimiento(
            @Valid @RequestBody MovimientoCajaRequest request) {
        MovimientoCajaResponse response = tesoreriaService.registrarMovimiento(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Movimiento de caja registrado exitosamente"));
    }
}
