package com.cleaningmanager.cliente;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LlaveRepository extends JpaRepository<Llave, Long> {

    @EntityGraph(attributePaths = {"cliente", "empleado"})
    List<Llave> findByClienteIdOrderByEtiqueta(Long clienteId);

    @EntityGraph(attributePaths = {"cliente", "empleado"})
    List<Llave> findByEmpleadoIdOrderByClienteNombre(Long empleadoId);
}
