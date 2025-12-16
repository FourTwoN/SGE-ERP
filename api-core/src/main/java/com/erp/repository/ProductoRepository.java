package com.erp.repository;

import com.erp.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    Page<Producto> findByActivoTrue(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
           "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :busqueda, '%')))")
    Page<Producto> buscar(@Param("busqueda") String busqueda, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.esServicio = false AND p.stockActual <= p.stockMinimo")
    List<Producto> findProductosConStockBajo();

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.esServicio = false")
    List<Producto> findProductosFisicos();
}
