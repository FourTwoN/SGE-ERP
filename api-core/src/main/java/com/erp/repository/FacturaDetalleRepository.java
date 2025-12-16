package com.erp.repository;

import com.erp.entity.FacturaDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FacturaDetalleRepository extends JpaRepository<FacturaDetalle, Long> {

    @Query("SELECT fd FROM FacturaDetalle fd WHERE fd.factura.id = :facturaId")
    List<FacturaDetalle> findByFacturaId(@Param("facturaId") Long facturaId);

    @Query("SELECT fd.producto.id, fd.producto.nombre, SUM(fd.cantidad) as totalCantidad, SUM(fd.subtotal) as totalMonto " +
           "FROM FacturaDetalle fd " +
           "WHERE fd.factura.fecha BETWEEN :fechaDesde AND :fechaHasta " +
           "AND fd.factura.estado NOT IN ('ANULADA', 'BORRADOR') " +
           "GROUP BY fd.producto.id, fd.producto.nombre " +
           "ORDER BY totalMonto DESC")
    List<Object[]> findTopProductos(@Param("fechaDesde") LocalDate fechaDesde, @Param("fechaHasta") LocalDate fechaHasta);
}
