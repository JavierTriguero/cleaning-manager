package com.cleaningmanager.parte;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface ParteFotoRepository extends JpaRepository<ParteFoto, Long> {

    /** Datos de las fotos sin los bytes: para listarlas no hace falta leer las imagenes. */
    interface FotoInfo {
        Long getId();

        Long getParteId();

        Instant getCreatedAt();
    }

    @Query("""
            select f.id as id, f.parte.id as parteId, f.createdAt as createdAt from ParteFoto f
            where f.parte.id in :parteIds order by f.createdAt
            """)
    List<FotoInfo> findInfoByParteIds(@Param("parteIds") Collection<Long> parteIds);

    long countByParteId(Long parteId);
}
