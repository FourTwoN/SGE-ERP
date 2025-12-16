package com.erp.service;

import com.erp.dto.request.MovimientoCajaRequest;
import com.erp.dto.response.MovimientoCajaResponse;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.SaldoCuentaResponse;
import com.erp.entity.Factura;
import com.erp.entity.FacturaCompra;
import com.erp.entity.MovimientoCaja;
import com.erp.entity.enums.MedioPago;
import com.erp.entity.enums.TipoMovimientoCaja;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.MovimientoCajaMapper;
import com.erp.repository.FacturaCompraRepository;
import com.erp.repository.FacturaRepository;
import com.erp.repository.MovimientoCajaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TesoreriaService {

    private final MovimientoCajaRepository movimientoCajaRepository;
    private final FacturaRepository facturaRepository;
    private final FacturaCompraRepository facturaCompraRepository;
    private final MovimientoCajaMapper movimientoCajaMapper;

    @Transactional(readOnly = true)
    public PageResponse<MovimientoCajaResponse> findAllMovimientos(Pageable pageable) {
        Page<MovimientoCaja> page = movimientoCajaRepository.findAllOrdered(pageable);
        return PageResponse.from(page.map(movimientoCajaMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<MovimientoCajaResponse> findMovimientosByCuenta(String cuenta) {
        return movimientoCajaRepository.findByCuenta(cuenta).stream()
                .map(movimientoCajaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MovimientoCajaResponse> findMovimientosByFecha(LocalDate desde, LocalDate hasta) {
        return movimientoCajaRepository.findByFechaBetween(desde, hasta).stream()
                .map(movimientoCajaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SaldoCuentaResponse> getSaldosPorCuenta() {
        return movimientoCajaRepository.findDistinctCuentas().stream()
                .map(cuenta -> SaldoCuentaResponse.builder()
                        .cuenta(cuenta)
                        .saldo(movimientoCajaRepository.calcularSaldoByCuenta(cuenta))
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal getSaldoCuenta(String cuenta) {
        return movimientoCajaRepository.calcularSaldoByCuenta(cuenta);
    }

    @Transactional
    public MovimientoCajaResponse registrarMovimiento(MovimientoCajaRequest request) {
        log.info("Registrando movimiento de caja: {} - {} - {}",
                request.getTipo(), request.getMedioPago(), request.getMonto());

        MovimientoCaja.MovimientoCajaBuilder builder = MovimientoCaja.builder()
                .fecha(request.getFecha() != null ? request.getFecha() : LocalDate.now())
                .tipo(request.getTipo())
                .medioPago(request.getMedioPago())
                .monto(request.getMonto())
                .cuenta(request.getCuenta())
                .descripcion(request.getDescripcion())
                .documentoReferencia(request.getDocumentoReferencia());

        if (request.getFacturaVentaId() != null) {
            Factura factura = facturaRepository.findById(request.getFacturaVentaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Factura", request.getFacturaVentaId()));
            builder.facturaVenta(factura);
        }

        if (request.getFacturaCompraId() != null) {
            FacturaCompra facturaCompra = facturaCompraRepository.findById(request.getFacturaCompraId())
                    .orElseThrow(() -> new ResourceNotFoundException("Factura de compra", request.getFacturaCompraId()));
            builder.facturaCompra(facturaCompra);
        }

        MovimientoCaja movimiento = builder.build();
        movimiento = movimientoCajaRepository.save(movimiento);

        log.info("Movimiento de caja registrado ID: {}", movimiento.getId());
        return movimientoCajaMapper.toResponse(movimiento);
    }

    @Transactional
    public void registrarCobro(Factura factura, MedioPago medioPago, String cuenta) {
        MovimientoCaja movimiento = MovimientoCaja.builder()
                .fecha(LocalDate.now())
                .tipo(TipoMovimientoCaja.INGRESO)
                .medioPago(medioPago)
                .monto(factura.getTotal())
                .cuenta(cuenta)
                .descripcion("Cobro factura " + factura.getNumeroCompleto())
                .documentoReferencia(factura.getNumeroCompleto())
                .facturaVenta(factura)
                .build();

        movimientoCajaRepository.save(movimiento);
        log.info("Cobro registrado para factura: {}", factura.getNumeroCompleto());
    }

    @Transactional
    public void registrarPago(FacturaCompra factura, MedioPago medioPago, String cuenta) {
        MovimientoCaja movimiento = MovimientoCaja.builder()
                .fecha(LocalDate.now())
                .tipo(TipoMovimientoCaja.EGRESO)
                .medioPago(medioPago)
                .monto(factura.getTotal())
                .cuenta(cuenta)
                .descripcion("Pago factura compra " + factura.getNumero())
                .documentoReferencia(factura.getTipoComprobante() + "-" + factura.getNumero())
                .facturaCompra(factura)
                .build();

        movimientoCajaRepository.save(movimiento);
        log.info("Pago registrado para factura de compra: {}", factura.getNumero());
    }
}
