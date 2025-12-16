package com.erp.repository;

import com.erp.entity.Proveedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    Optional<Proveedor> findByCuit(String cuit);

    boolean existsByCuit(String cuit);

    Page<Proveedor> findByActivoTrue(Pageable pageable);

    @Query("SELECT p FROM Proveedor p WHERE p.activo = true AND " +
           "(LOWER(p.razonSocial) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "p.cuit LIKE CONCAT('%', :busqueda, '%'))")
    Page<Proveedor> buscar(@Param("busqueda") String busqueda, Pageable pageable);
}
