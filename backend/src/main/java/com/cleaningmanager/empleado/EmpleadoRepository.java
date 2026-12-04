package com.cleaningmanager.empleado;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    @EntityGraph(attributePaths = "user")
    List<Empleado> findAllByOrderByActivoDescNombreAscApellidosAsc();

    @EntityGraph(attributePaths = "user")
    Optional<Empleado> findWithUserById(Long id);

    Optional<Empleado> findByUserId(Long userId);

    boolean existsByDniIgnoreCase(String dni);

    boolean existsByDniIgnoreCaseAndIdNot(String dni, Long id);
}
