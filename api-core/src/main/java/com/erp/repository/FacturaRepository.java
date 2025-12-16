package com.erp.repository;

import com.erp.entity.Factura;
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
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    @Query("SELECT f FROM Factura f LEFT JOIN FETCH f.cliente LEFT JOIN FETCH f.detalles d LEFT JOIN FETCH d.producto WHERE f.id = :id")
    Optional<Factura> findByIdWithDetalles(@Param("id") Long id);

    @Query("SELECT DISTINCT f FROM Factura f LEFT JOIN FETCH f.cliente WHERE f.estado != 'ANULADA' ORDER BY f.fecha DESC")
    Page<Factura> findAllActive(Pageable pageable);

    @Query("SELECT f FROM Factura f WHERE f.cliente.id = :clienteId AND f.estado != 'ANULADA'")
    List<Factura> findByClienteId(@Param("clienteId") Long clienteId);

    @Query("SELECT f FROM Factura f WHERE f.estado = :estado")
    List<Factura> findByEstado(@Param("estado") EstadoFactura estado);

    @Query("SELECT f FROM Factura f WHERE f.fecha BETWEEN :fechaDesde AND :fechaHasta AND f.estado != 'ANULADA'")
    List<Factura> findByFechaBetween(@Param("fechaDesde") LocalDate fechaDesde, @Param("fechaHasta") LocalDate fechaHasta);

    @Query("SELECT f FROM Factura f WHERE f.estado = 'EMITIDA' AND f.fechaVencimiento < :fecha")
    List<Factura> findVencidas(@Param("fecha") LocalDate fecha);

    @Query("SELECT MAX(CAST(f.numero AS integer)) FROM Factura f WHERE f.puntoVenta = :puntoVenta")
    Optional<Integer> findMaxNumeroByPuntoVenta(@Param("puntoVenta") String puntoVenta);
}
