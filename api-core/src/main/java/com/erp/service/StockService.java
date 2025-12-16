package com.erp.service;

import com.erp.dto.request.MovimientoStockRequest;
import com.erp.dto.response.MovimientoStockResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.MovimientoStock;
import com.erp.entity.Producto;
import com.erp.entity.enums.TipoMovimientoStock;
import com.erp.exception.InsufficientStockException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.MovimientoStockMapper;
import com.erp.repository.MovimientoStockRepository;
import com.erp.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final MovimientoStockRepository movimientoStockRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoStockMapper movimientoStockMapper;

    @Transactional(readOnly = true)
    public PageResponse<MovimientoStockResponse> findAllMovimientos(Pageable pageable) {
        Page<MovimientoStock> page = movimientoStockRepository.findAllWithProducto(pageable);
        return PageResponse.from(page.map(movimientoStockMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<MovimientoStockResponse> findMovimientosByProducto(Long productoId) {
        return movimientoStockRepository.findByProductoId(productoId).stream()
                .map(movimientoStockMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovimientoStockResponse registrarMovimiento(MovimientoStockRequest request) {
        log.info("Registrando movimiento de stock para producto ID: {}", request.getProductoId());

        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto", request.getProductoId()));

        if (producto.getEsServicio()) {
            throw new IllegalArgumentException("No se pueden registrar movimientos de stock para servicios");
        }

        BigDecimal stockAnterior = producto.getStockActual();
        BigDecimal cantidad = request.getCantidad();
        BigDecimal stockPosterior;

        switch (request.getTipo()) {
            case ENTRADA, AJUSTE_POSITIVO -> stockPosterior = stockAnterior.add(cantidad);
            case SALIDA, AJUSTE_NEGATIVO -> {
                if (stockAnterior.compareTo(cantidad) < 0) {
                    throw new InsufficientStockException(producto.getCodigo(), cantidad, stockAnterior);
                }
                stockPosterior = stockAnterior.subtract(cantidad);
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento no válido");
        }

        MovimientoStock movimiento = MovimientoStock.builder()
                .producto(producto)
                .tipo(request.getTipo())
                .cantidad(cantidad)
                .stockAnterior(stockAnterior)
                .stockPosterior(stockPosterior)
                .motivo(request.getMotivo())
                .documentoReferencia("AJUSTE-" + System.currentTimeMillis())
                .fecha(LocalDateTime.now())
                .build();

        movimiento = movimientoStockRepository.save(movimiento);

        producto.setStockActual(stockPosterior);
        productoRepository.save(producto);

        log.info("Movimiento de stock registrado. Producto: {}, Tipo: {}, Cantidad: {}, Stock anterior: {}, Stock posterior: {}",
                producto.getCodigo(), request.getTipo(), cantidad, stockAnterior, stockPosterior);

        return movimientoStockMapper.toResponse(movimiento);
    }

    @Transactional
    public void registrarSalida(Producto producto, BigDecimal cantidad, String documentoReferencia) {
        if (producto.getEsServicio()) {
            return;
        }

        BigDecimal stockAnterior = producto.getStockActual();

        if (stockAnterior.compareTo(cantidad) < 0) {
            throw new InsufficientStockException(producto.getCodigo(), cantidad, stockAnterior);
        }

        BigDecimal stockPosterior = stockAnterior.subtract(cantidad);

        MovimientoStock movimiento = MovimientoStock.builder()
                .producto(producto)
                .tipo(TipoMovimientoStock.SALIDA)
                .cantidad(cantidad)
                .stockAnterior(stockAnterior)
                .stockPosterior(stockPosterior)
                .documentoReferencia(documentoReferencia)
                .motivo("Venta")
                .fecha(LocalDateTime.now())
                .build();

        movimientoStockRepository.save(movimiento);

        producto.setStockActual(stockPosterior);
        productoRepository.save(producto);
    }

    @Transactional
    public void registrarEntrada(Producto producto, BigDecimal cantidad, String documentoReferencia) {
        if (producto.getEsServicio()) {
            return;
        }

        BigDecimal stockAnterior = producto.getStockActual();
        BigDecimal stockPosterior = stockAnterior.add(cantidad);

        MovimientoStock movimiento = MovimientoStock.builder()
                .producto(producto)
                .tipo(TipoMovimientoStock.ENTRADA)
                .cantidad(cantidad)
                .stockAnterior(stockAnterior)
                .stockPosterior(stockPosterior)
                .documentoReferencia(documentoReferencia)
                .motivo("Compra")
                .fecha(LocalDateTime.now())
                .build();

        movimientoStockRepository.save(movimiento);

        producto.setStockActual(stockPosterior);
        productoRepository.save(producto);
    }
}
