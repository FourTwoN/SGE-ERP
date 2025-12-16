package com.erp.repository;

import com.erp.entity.MovimientoCaja;
import com.erp.entity.enums.TipoMovimientoCaja;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    @Query("SELECT mc FROM MovimientoCaja mc ORDER BY mc.fecha DESC, mc.createdAt DESC")
    Page<MovimientoCaja> findAllOrdered(Pageable pageable);

    @Query("SELECT mc FROM MovimientoCaja mc WHERE mc.cuenta = :cuenta ORDER BY mc.fecha DESC")
    List<MovimientoCaja> findByCuenta(@Param("cuenta") String cuenta);

    @Query("SELECT mc FROM MovimientoCaja mc WHERE mc.fecha BETWEEN :fechaDesde AND :fechaHasta ORDER BY mc.fecha DESC")
    List<MovimientoCaja> findByFechaBetween(@Param("fechaDesde") LocalDate fechaDesde, @Param("fechaHasta") LocalDate fechaHasta);

    @Query("SELECT mc FROM MovimientoCaja mc WHERE mc.tipo = :tipo ORDER BY mc.fecha DESC")
    List<MovimientoCaja> findByTipo(@Param("tipo") TipoMovimientoCaja tipo);

    @Query("SELECT COALESCE(SUM(CASE WHEN mc.tipo = 'INGRESO' THEN mc.monto ELSE -mc.monto END), 0) FROM MovimientoCaja mc WHERE mc.cuenta = :cuenta")
    BigDecimal calcularSaldoByCuenta(@Param("cuenta") String cuenta);

    @Query("SELECT DISTINCT mc.cuenta FROM MovimientoCaja mc ORDER BY mc.cuenta")
    List<String> findDistinctCuentas();

    @Query("SELECT mc FROM MovimientoCaja mc WHERE mc.facturaVenta.id = :facturaId")
    List<MovimientoCaja> findByFacturaVentaId(@Param("facturaId") Long facturaId);

    @Query("SELECT mc FROM MovimientoCaja mc WHERE mc.facturaCompra.id = :facturaCompraId")
    List<MovimientoCaja> findByFacturaCompraId(@Param("facturaCompraId") Long facturaCompraId);
}
