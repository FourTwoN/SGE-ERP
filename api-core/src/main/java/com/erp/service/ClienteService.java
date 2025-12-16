package com.erp.service;

import com.erp.dto.request.ClienteRequest;
import com.erp.dto.response.ClienteResponse;
import com.erp.dto.response.PageResponse;
import com.erp.entity.Cliente;
import com.erp.exception.BusinessException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.mapper.ClienteMapper;
import com.erp.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Transactional(readOnly = true)
    public PageResponse<ClienteResponse> findAll(Pageable pageable) {
        Page<Cliente> page = clienteRepository.findByActivoTrue(pageable);
        return PageResponse.from(page.map(clienteMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ClienteResponse> search(String busqueda, Pageable pageable) {
        Page<Cliente> page = clienteRepository.buscar(busqueda, pageable);
        return PageResponse.from(page.map(clienteMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ClienteResponse findById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        return clienteMapper.toResponse(cliente);
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        log.info("Creando cliente: {}", request.getRazonSocial());

        if (clienteRepository.existsByCuit(request.getCuit())) {
            throw new BusinessException("Ya existe un cliente con el CUIT: " + request.getCuit());
        }

        Cliente cliente = clienteMapper.toEntity(request);
        cliente = clienteRepository.save(cliente);

        log.info("Cliente creado con ID: {}", cliente.getId());
        return clienteMapper.toResponse(cliente);
    }

    @Transactional
    public ClienteResponse update(Long id, ClienteRequest request) {
        log.info("Actualizando cliente ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));

        if (!cliente.getCuit().equals(request.getCuit()) &&
            clienteRepository.existsByCuit(request.getCuit())) {
            throw new BusinessException("Ya existe un cliente con el CUIT: " + request.getCuit());
        }

        clienteMapper.updateEntity(cliente, request);
        cliente = clienteRepository.save(cliente);

        log.info("Cliente actualizado: {}", cliente.getId());
        return clienteMapper.toResponse(cliente);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Desactivando cliente ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));

        cliente.setActivo(false);
        clienteRepository.save(cliente);

        log.info("Cliente desactivado: {}", id);
    }
}
