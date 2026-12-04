package com.cleaningmanager.parte;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ParteRepository extends JpaRepository<Parte, Long> {

    @EntityGraph(attributePaths = {"cliente", "empleado"})
    @Query("""
            select p from Parte p
            where p.fecha between :desde and :hasta
              and (:clienteId is null or p.cliente.id = :clienteId)
              and (:empleadoId is null or p.empleado.id = :empleadoId)
              and (:estado is null or p.estado = :estado)
            order by p.fecha, p.horaPrevista nulls last, p.cliente.nombre
            """)
    List<Parte> search(@Param("desde") LocalDate desde,
                       @Param("hasta") LocalDate hasta,
                       @Param("clienteId") Long clienteId,
                       @Param("empleadoId") Long empleadoId,
                       @Param("estado") EstadoParte estado);

    /** Pares (linea, fecha) que ya tienen parte: el planificador se los salta. */
    @Query("""
            select p.contratoLineaId as lineaId, p.fecha as fecha from Parte p
            where p.contratoLineaId in :lineaIds and p.fecha between :desde and :hasta
            """)
    List<LineaFecha> findLineaFechas(@Param("lineaIds") Collection<Long> lineaIds,
                                     @Param("desde") LocalDate desde,
                                     @Param("hasta") LocalDate hasta);

    interface LineaFecha {
        Long getLineaId();

        LocalDate getFecha();
    }

    /** Ultimo dia para el que se han generado partes de un contrato (null si ninguno). */
    @Query("""
            select max(p.fecha) from Parte p
            where p.contratoLineaId in (select l.id from ContratoLinea l where l.contrato.id = :contratoId)
            """)
    LocalDate findUltimaFechaGenerada(@Param("contratoId") Long contratoId);

    /**
     * Borra los partes aun pendientes de un contrato a partir de una fecha. Los que ya estan
     * en curso, realizados, con incidencia o cancelados se conservan: son historial.
     */
    // Sin clearAutomatically: vaciar el contexto dejaria desconectado el contrato que el
    // servicio esta editando en la misma transaccion. No se cargan partes antes de esto.
    @Modifying(flushAutomatically = true)
    @Query("""
            delete from Parte p
            where p.estado = com.cleaningmanager.parte.EstadoParte.PENDIENTE
              and p.fecha >= :desde
              and p.contratoLineaId in (select l.id from ContratoLinea l where l.contrato.id = :contratoId)
            """)
    int deletePendientesDeContratoDesde(@Param("contratoId") Long contratoId, @Param("desde") LocalDate desde);
}
