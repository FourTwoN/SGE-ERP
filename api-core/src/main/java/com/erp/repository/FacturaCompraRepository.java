package com.erp.repository;

import com.erp.entity.FacturaCompra;
import com.erp.entity.enums.EstadoFactura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaCompraRepository extends JpaRepository<FacturaCompra, Long> {

    @Query("SELECT fc FROM FacturaCompra fc LEFT JOIN FETCH fc.proveedor LEFT JOIN FETCH fc.detalles d LEFT JOIN FETCH d.producto WHERE fc.id = :id")
    Optional<FacturaCompra> findByIdWithDetalles(@Param("id") Long id);

    @Query("SELECT DISTINCT fc FROM FacturaCompra fc LEFT JOIN FETCH fc.proveedor WHERE fc.estado != 'ANULADA' ORDER BY fc.fecha DESC")
    Page<FacturaCompra> findAllActive(Pageable pageable);

    @Query("SELECT fc FROM FacturaCompra fc WHERE fc.proveedor.id = :proveedorId AND fc.estado != 'ANULADA'")
    List<FacturaCompra> findByProveedorId(@Param("proveedorId") Long proveedorId);

    @Query("SELECT fc FROM FacturaCompra fc WHERE fc.estado = :estado")
    List<FacturaCompra> findByEstado(@Param("estado") EstadoFactura estado);

    @Query("SELECT fc FROM FacturaCompra fc WHERE fc.fecha BETWEEN :fechaDesde AND :fechaHasta AND fc.estado != 'ANULADA'")
    List<FacturaCompra> findByFechaBetween(@Param("fechaDesde") LocalDate fechaDesde, @Param("fechaHasta") LocalDate fechaHasta);

    @Query("SELECT fc FROM FacturaCompra fc WHERE fc.estado = 'PENDIENTE' AND fc.fechaVencimiento < :fecha")
    List<FacturaCompra> findVencidas(@Param("fecha") LocalDate fecha);
}
