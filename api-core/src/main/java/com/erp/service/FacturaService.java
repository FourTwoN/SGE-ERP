package com.erp.service;

import com.erp.dto.request.FacturaDetalleRequest;
import com.erp.dto.request.FacturaRequest;
import com.erp.dto.response.FacturaResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.*;
import com.erp.entity.enums.EstadoFactura;
import com.erp.entity.enums.MedioPago;
import com.erp.entity.enums.TipoMovimientoCaja;
import com.erp.exception.BusinessException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.FacturaMapper;
import com.erp.repository.ClienteRepository;
import com.erp.repository.FacturaRepository;
import com.erp.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final FacturaMapper facturaMapper;
    private final StockService stockService;
    private final TesoreriaService tesoreriaService;

    private static final String PUNTO_VENTA_DEFAULT = "0001";
    private static final BigDecimal IVA_21 = new BigDecimal("21.00");
    private static final BigDecimal IVA_105 = new BigDecimal("10.50");

    @Transactional(readOnly = true)
    public PageResponse<FacturaResponse> findAll(Pageable pageable) {
        Page<Factura> page = facturaRepository.findAllActive(pageable);
        return PageResponse.from(page.map(facturaMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public FacturaResponse findById(Long id) {
        Factura factura = facturaRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura", id));
        return facturaMapper.toResponse(factura);
    }

    @Transactional
    public FacturaResponse create(FacturaRequest request) {
        log.info("Creando factura tipo {} para cliente ID: {}", request.getTipo(), request.getClienteId());

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));

        String numero = generarNumeroFactura();

        Factura factura = Factura.builder()
                .tipo(request.getTipo())
                .puntoVenta(PUNTO_VENTA_DEFAULT)
                .numero(numero)
                .fecha(request.getFecha() != null ? request.getFecha() : LocalDate.now())
                .fechaVencimiento(request.getFechaVencimiento())
                .cliente(cliente)
                .descuento(request.getDescuento() != null ? request.getDescuento() : BigDecimal.ZERO)
                .observaciones(request.getObservaciones())
                .estado(EstadoFactura.BORRADOR)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal iva21 = BigDecimal.ZERO;
        BigDecimal iva105 = BigDecimal.ZERO;

        for (FacturaDetalleRequest detalleReq : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalleReq.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", detalleReq.getProductoId()));

            BigDecimal precioUnitario = detalleReq.getPrecioUnitario() != null
                    ? detalleReq.getPrecioUnitario()
                    : producto.getPrecioVenta();

            BigDecimal cantidad = detalleReq.getCantidad();
            BigDecimal descuentoDetalle = detalleReq.getDescuento() != null
                    ? detalleReq.getDescuento()
                    : BigDecimal.ZERO;

            BigDecimal subtotalDetalle = precioUnitario.multiply(cantidad)
                    .subtract(descuentoDetalle)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal alicuotaIva = detalleReq.getAlicuotaIva() != null
                    ? detalleReq.getAlicuotaIva()
                    : IVA_21;

            FacturaDetalle detalle = FacturaDetalle.builder()
                    .producto(producto)
                    .descripcion(detalleReq.getDescripcion() != null
                            ? detalleReq.getDescripcion()
                            : producto.getNombre())
                    .cantidad(cantidad)
                    .precioUnitario(precioUnitario)
                    .descuento(descuentoDetalle)
                    .subtotal(subtotalDetalle)
                    .alicuotaIva(alicuotaIva)
                    .build();

            factura.addDetalle(detalle);
            subtotal = subtotal.add(subtotalDetalle);

            BigDecimal ivaDetalle = subtotalDetalle.multiply(alicuotaIva)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            if (alicuotaIva.compareTo(IVA_21) == 0) {
                iva21 = iva21.add(ivaDetalle);
            } else if (alicuotaIva.compareTo(IVA_105) == 0) {
                iva105 = iva105.add(ivaDetalle);
            }
        }

        BigDecimal subtotalNeto = subtotal.subtract(factura.getDescuento());
        BigDecimal total = subtotalNeto.add(iva21).add(iva105);

        factura.setSubtotal(subtotal);
        factura.setSubtotalNeto(subtotalNeto);
        factura.setIva21(iva21);
        factura.setIva105(iva105);
        factura.setTotal(total);

        factura = facturaRepository.save(factura);

        log.info("Factura creada: {}", factura.getNumeroCompleto());
        return facturaMapper.toResponse(factura);
    }

    @Transactional
    public FacturaResponse emitir(Long id) {
        log.info("Emitiendo factura ID: {}", id);

        Factura factura = facturaRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura", id));

        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new BusinessException("Solo se pueden emitir facturas en estado BORRADOR");
        }

        for (FacturaDetalle detalle : factura.getDetalles()) {
            stockService.registrarSalida(
                    detalle.getProducto(),
                    detalle.getCantidad(),
                    factura.getNumeroCompleto()
            );
        }

        factura.setEstado(EstadoFactura.EMITIDA);
        factura = facturaRepository.save(factura);

        log.info("Factura emitida: {}", factura.getNumeroCompleto());
        return facturaMapper.toResponse(factura);
    }

    @Transactional
    public FacturaResponse cobrar(Long id, MedioPago medioPago, String cuenta) {
        log.info("Cobrando factura ID: {}", id);

        Factura factura = facturaRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura", id));

        if (factura.getEstado() != EstadoFactura.EMITIDA) {
            throw new BusinessException("Solo se pueden cobrar facturas en estado EMITIDA");
        }

        tesoreriaService.registrarCobro(factura, medioPago, cuenta);

        factura.setEstado(EstadoFactura.COBRADA);
        factura = facturaRepository.save(factura);

        log.info("Factura cobrada: {}", factura.getNumeroCompleto());
        return facturaMapper.toResponse(factura);
    }

    @Transactional
    public FacturaResponse anular(Long id) {
        log.info("Anulando factura ID: {}", id);

        Factura factura = facturaRepository.findByIdWithDetalles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Factura", id));

        if (factura.getEstado() == EstadoFactura.ANULADA) {
            throw new BusinessException("La factura ya está anulada");
        }

        factura.setEstado(EstadoFactura.ANULADA);
        factura = facturaRepository.save(factura);

        log.info("Factura anulada: {}", factura.getNumeroCompleto());
        return facturaMapper.toResponse(factura);
    }

    @Transactional(readOnly = true)
    public List<Factura> findByFechaBetween(LocalDate desde, LocalDate hasta) {
        return facturaRepository.findByFechaBetween(desde, hasta);
    }

    private String generarNumeroFactura() {
        Integer maxNumero = facturaRepository.findMaxNumeroByPuntoVenta(PUNTO_VENTA_DEFAULT)
                .orElse(0);
        return String.format("%08d", maxNumero + 1);
    }
}
