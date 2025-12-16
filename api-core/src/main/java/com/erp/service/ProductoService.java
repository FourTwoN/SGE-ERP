package com.erp.service;

import com.erp.dto.request.ProductoRequest;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.ProductoResponse;
import com.erp.entity.Producto;
import com.erp.exception.BusinessException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.ProductoMapper;
import com.erp.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;

    @Transactional(readOnly = true)
    public PageResponse<ProductoResponse> findAll(Pageable pageable) {
        Page<Producto> page = productoRepository.findByActivoTrue(pageable);
        return PageResponse.from(page.map(productoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductoResponse> search(String busqueda, Pageable pageable) {
        Page<Producto> page = productoRepository.buscar(busqueda, pageable);
        return PageResponse.from(page.map(productoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProductoResponse findById(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
        return productoMapper.toResponse(producto);
    }

    @Transactional(readOnly = true)
    public Producto findEntityById(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> findProductosConStockBajo() {
        return productoRepository.findProductosConStockBajo().stream()
                .map(productoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductoResponse create(ProductoRequest request) {
        log.info("Creando producto: {}", request.getNombre());

        if (productoRepository.existsByCodigo(request.getCodigo())) {
            throw new BusinessException("Ya existe un producto con el código: " + request.getCodigo());
        }

        Producto producto = productoMapper.toEntity(request);
        if (request.getStockMinimo() != null) {
            producto.setStockMinimo(request.getStockMinimo());
        }
        if (request.getEsServicio() != null) {
            producto.setEsServicio(request.getEsServicio());
        }

        producto = productoRepository.save(producto);

        log.info("Producto creado con ID: {}", producto.getId());
        return productoMapper.toResponse(producto);
    }

    @Transactional
    public ProductoResponse update(Long id, ProductoRequest request) {
        log.info("Actualizando producto ID: {}", id);

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        if (!producto.getCodigo().equals(request.getCodigo()) &&
            productoRepository.existsByCodigo(request.getCodigo())) {
            throw new BusinessException("Ya existe un producto con el código: " + request.getCodigo());
        }

        productoMapper.updateEntity(producto, request);
        producto = productoRepository.save(producto);

        log.info("Producto actualizado: {}", producto.getId());
        return productoMapper.toResponse(producto);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Desactivando producto ID: {}", id);

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        producto.setActivo(false);
        productoRepository.save(producto);

        log.info("Producto desactivado: {}", id);
    }

    @Transactional
    public void updateStock(Long productoId, BigDecimal cantidad) {
        Producto producto = findEntityById(productoId);
        producto.setStockActual(producto.getStockActual().add(cantidad));
        productoRepository.save(producto);
    }
}
