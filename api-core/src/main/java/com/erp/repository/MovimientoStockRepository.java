package com.erp.repository;

import com.erp.entity.MovimientoStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {

    @Query("SELECT ms FROM MovimientoStock ms LEFT JOIN FETCH ms.producto ORDER BY ms.fecha DESC")
    Page<MovimientoStock> findAllWithProducto(Pageable pageable);

    @Query("SELECT ms FROM MovimientoStock ms WHERE ms.producto.id = :productoId ORDER BY ms.fecha DESC")
    List<MovimientoStock> findByProductoId(@Param("productoId") Long productoId);

    @Query("SELECT ms FROM MovimientoStock ms WHERE ms.fecha BETWEEN :fechaDesde AND :fechaHasta ORDER BY ms.fecha DESC")
    List<MovimientoStock> findByFechaBetween(@Param("fechaDesde") LocalDateTime fechaDesde, @Param("fechaHasta") LocalDateTime fechaHasta);
}
