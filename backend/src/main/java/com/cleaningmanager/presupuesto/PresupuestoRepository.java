package com.cleaningmanager.presupuesto;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    @EntityGraph(attributePaths = "cliente")
    @Query("""
            select p from Presupuesto p
            where (:clienteId is null or p.cliente.id = :clienteId)
              and (:estado is null or p.estado = :estado)
            order by p.fecha desc, p.numero desc
            """)
    List<Presupuesto> search(@Param("clienteId") Long clienteId, @Param("estado") EstadoPresupuesto estado);

    /**
     * Mayor correlativo emitido con ese prefijo, comparado como numero: como texto,
     * "P-2026-999" quedaria por encima de "P-2026-1000".
     */
    @Query("""
            select max(cast(substring(p.numero, length(:prefijo) + 1) as integer)) from Presupuesto p
            where p.numero like concat(:prefijo, '%')
            """)
    Integer findUltimoCorrelativo(@Param("prefijo") String prefijo);
}
