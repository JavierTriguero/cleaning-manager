package com.cleaningmanager.cliente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /** Busca por nombre, CIF, direccion o poblacion. Con {@code q} null devuelve todos. */
    @Query("""
            select c from Cliente c
            where (:soloActivos = false or c.activo = true)
              and (:q is null
                   or lower(c.nombre) like lower(concat('%', cast(:q as string), '%'))
                   or lower(c.cif) like lower(concat('%', cast(:q as string), '%'))
                   or lower(c.direccion) like lower(concat('%', cast(:q as string), '%'))
                   or lower(c.poblacion) like lower(concat('%', cast(:q as string), '%')))
            order by c.nombre
            """)
    List<Cliente> search(@Param("q") String q, @Param("soloActivos") boolean soloActivos);

    boolean existsByCifIgnoreCase(String cif);

    boolean existsByCifIgnoreCaseAndIdNot(String cif, Long id);
}
