package com.erp.service;

import com.erp.dto.request.ProveedorRequest;
import com.erp.dto.response.PageResponse;
import com.erp.dto.response.ProveedorResponse;
import com.erp.entity.Proveedor;
import com.erp.exception.BusinessException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.ProveedorMapper;
import com.erp.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final ProveedorMapper proveedorMapper;

    @Transactional(readOnly = true)
    public PageResponse<ProveedorResponse> findAll(Pageable pageable) {
        Page<Proveedor> page = proveedorRepository.findByActivoTrue(pageable);
        return PageResponse.from(page.map(proveedorMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProveedorResponse> search(String busqueda, Pageable pageable) {
        Page<Proveedor> page = proveedorRepository.buscar(busqueda, pageable);
        return PageResponse.from(page.map(proveedorMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProveedorResponse findById(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", id));
        return proveedorMapper.toResponse(proveedor);
    }

    @Transactional
    public ProveedorResponse create(ProveedorRequest request) {
        log.info("Creando proveedor: {}", request.getRazonSocial());

        if (proveedorRepository.existsByCuit(request.getCuit())) {
            throw new BusinessException("Ya existe un proveedor con el CUIT: " + request.getCuit());
        }

        Proveedor proveedor = proveedorMapper.toEntity(request);
        proveedor = proveedorRepository.save(proveedor);

        log.info("Proveedor creado con ID: {}", proveedor.getId());
        return proveedorMapper.toResponse(proveedor);
    }

    @Transactional
    public ProveedorResponse update(Long id, ProveedorRequest request) {
        log.info("Actualizando proveedor ID: {}", id);

        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", id));

        if (!proveedor.getCuit().equals(request.getCuit()) &&
            proveedorRepository.existsByCuit(request.getCuit())) {
            throw new BusinessException("Ya existe un proveedor con el CUIT: " + request.getCuit());
        }

        proveedorMapper.updateEntity(proveedor, request);
        proveedor = proveedorRepository.save(proveedor);

        log.info("Proveedor actualizado: {}", proveedor.getId());
        return proveedorMapper.toResponse(proveedor);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Desactivando proveedor ID: {}", id);

        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", id));

        proveedor.setActivo(false);
        proveedorRepository.save(proveedor);

        log.info("Proveedor desactivado: {}", id);
    }
}
