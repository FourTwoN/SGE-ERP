package com.erp.repository;

import com.erp.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCuit(String cuit);

    boolean existsByCuit(String cuit);

    Page<Cliente> findByActivoTrue(Pageable pageable);

    @Query("SELECT c FROM Cliente c WHERE c.activo = true AND " +
           "(LOWER(c.razonSocial) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "c.cuit LIKE CONCAT('%', :busqueda, '%'))")
    Page<Cliente> buscar(@Param("busqueda") String busqueda, Pageable pageable);
}
