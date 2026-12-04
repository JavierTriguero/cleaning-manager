package com.cleaningmanager.contrato;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    @EntityGraph(attributePaths = "cliente")
    @Query("""
            select c from Contrato c
            where (:clienteId is null or c.cliente.id = :clienteId)
              and (:estado is null or c.estado = :estado)
            order by c.estado, c.cliente.nombre
            """)
    List<Contrato> search(@Param("clienteId") Long clienteId, @Param("estado") EstadoContrato estado);

    @EntityGraph(attributePaths = {"cliente", "presupuesto"})
    Optional<Contrato> findDetailById(Long id);

    Optional<Contrato> findByPresupuestoId(Long presupuestoId);

    /** Contratos activos que estan en vigor en algun dia del rango [desde, hasta]. */
    @EntityGraph(attributePaths = {"cliente", "lineas", "lineas.empleado"})
    @Query("""
            select distinct c from Contrato c
            where c.estado = com.cleaningmanager.contrato.EstadoContrato.ACTIVO
              and c.fechaInicio <= :hasta
              and (c.fechaFin is null or c.fechaFin >= :desde)
            """)
    List<Contrato> findVigentesEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    /**
     * Mayor correlativo emitido con ese prefijo, comparado como numero: como texto,
     * "P-2026-999" quedaria por encima de "P-2026-1000".
     */
    @Query("""
            select max(cast(substring(c.numero, length(:prefijo) + 1) as integer)) from Contrato c
            where c.numero like concat(:prefijo, '%')
            """)
    Integer findUltimoCorrelativo(@Param("prefijo") String prefijo);
}
