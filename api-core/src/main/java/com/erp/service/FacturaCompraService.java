package com.erp.service;

import com.erp.dto.request.FacturaCompraDetalleRequest;
import com.erp.dto.request.FacturaCompraRequest;
import com.erp.dto.response.FacturaCompraResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.*;
import com.erp.entity.enums.EstadoFactura;
import com.erp.entity.enums.MedioPago;
import com.erp.exception.BusinessException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.FacturaCompraMapper;
import com.erp.repository.FacturaCompraRepository;
import com.erp.repository.ProductoRepository;
import com.erp.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class FacturaCompraService {

    private final FacturaCompraRepository facturaCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final FacturaCompraMapper facturaCompraMapper;
    private final StockService stockService;
    private final TesoreriaService tesoreriaService;

    private static final BigDecimal IVA_21 = new BigDecimal("21.00");

    @Transactional(readOnly = true)
    public PageResponse<FacturaCompraResponse> findAll(Pageable pageable) {
        Page<FacturaCompra> page = facturaCompraRepository.findAllActive(pageable);
        return PageResponse.from(page.map(facturaCompraMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public FacturaCompraResponse findById(Long id) {
        FacturaCompra factura = facturaCompraRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura de compra", id));
        return facturaCompraMapper.toResponse(factura);
    }

    @Transactional
    public FacturaCompraResponse create(FacturaCompraRequest request) {
        log.info("Creando factura de compra del proveedor ID: {}", request.getProveedorId());

        Proveedor proveedor = proveedorRepository.findById(request.getProveedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", request.getProveedorId()));

        FacturaCompra factura = FacturaCompra.builder()
                .tipoComprobante(request.getTipoComprobante())
                .numero(request.getNumero())
                .fecha(request.getFecha() != null ? request.getFecha() : LocalDate.now())
                .fechaVencimiento(request.getFechaVencimiento())
                .proveedor(proveedor)
                .estado(EstadoFactura.PENDIENTE)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;

        for (FacturaCompraDetalleRequest detalleReq : request.getDetalles()) {
            Producto producto = null;
            if (detalleReq.getProductoId() != null) {
                producto = productoRepository.findById(detalleReq.getProductoId())
                        .orElseThrow(() -> new ResourceNotFoundException("Producto", detalleReq.getProductoId()));
            }

            BigDecimal subtotalDetalle = detalleReq.getPrecioUnitario()
                    .multiply(detalleReq.getCantidad())
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal alicuotaIva = detalleReq.getAlicuotaIva() != null
                    ? detalleReq.getAlicuotaIva()
                    : IVA_21;

            FacturaCompraDetalle detalle = FacturaCompraDetalle.builder()
                    .producto(producto)
                    .descripcion(detalleReq.getDescripcion())
                    .cantidad(detalleReq.getCantidad())
                    .precioUnitario(detalleReq.getPrecioUnitario())
                    .subtotal(subtotalDetalle)
                    .alicuotaIva(alicuotaIva)
                    .build();

            factura.addDetalle(detalle);
            subtotal = subtotal.add(subtotalDetalle);

            BigDecimal ivaDetalle = subtotalDetalle.multiply(alicuotaIva)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            iva = iva.add(ivaDetalle);

            if (producto != null && !producto.getEsServicio()) {
                stockService.registrarEntrada(
                        producto,
                        detalleReq.getCantidad(),
                        request.getTipoComprobante() + "-" + request.getNumero()
                );
            }
        }

        factura.setSubtotal(subtotal);
        factura.setIva(iva);
        factura.setTotal(subtotal.add(iva));

        factura = facturaCompraRepository.save(factura);

        log.info("Factura de compra creada ID: {}", factura.getId());
        return facturaCompraMapper.toResponse(factura);
    }

    @Transactional
    public FacturaCompraResponse pagar(Long id, MedioPago medioPago, String cuenta) {
        log.info("Pagando factura de compra ID: {}", id);

        FacturaCompra factura = facturaCompraRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura de compra", id));

        if (factura.getEstado() != EstadoFactura.PENDIENTE) {
            throw new BusinessException("Solo se pueden pagar facturas en estado PENDIENTE");
        }

        tesoreriaService.registrarPago(factura, medioPago, cuenta);

        factura.setEstado(EstadoFactura.PAGADA);
        factura = facturaCompraRepository.save(factura);

        log.info("Factura de compra pagada ID: {}", factura.getId());
        return facturaCompraMapper.toResponse(factura);
    }

    @Transactional
    public FacturaCompraResponse anular(Long id) {
        log.info("Anulando factura de compra ID: {}", id);

        FacturaCompra factura = facturaCompraRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura de compra", id));

        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new BusinessException("La factura ya está anulada");
        }

        factura.setEstado(EstadoFactura.ANULADA);
        factura = facturaCompraRepository.save(factura);

        log.info("Factura de compra anulada ID: {}", factura.getId());
        return facturaCompraMapper.toResponse(factura);
    }
}
