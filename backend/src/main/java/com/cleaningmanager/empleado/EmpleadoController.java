package com.cleaningmanager.empleado;

import com.cleaningmanager.empleado.dto.AccesoRequest;
import com.cleaningmanager.empleado.dto.EmpleadoRequest;
import com.cleaningmanager.empleado.dto.EmpleadoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Empleados", description = "Plantilla y acceso de los operarios a la aplicacion")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    @Operation(summary = "Lista de empleados, primero los activos")
    public List<EmpleadoResponse> list() {
        return empleadoService.list();
    }

    @GetMapping("/{id}")
    public EmpleadoResponse get(@PathVariable Long id) {
        return empleadoService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpleadoResponse create(@Valid @RequestBody EmpleadoRequest request) {
        return empleadoService.create(request);
    }

    @PutMapping("/{id}")
    public EmpleadoResponse update(@PathVariable Long id, @Valid @RequestBody EmpleadoRequest request) {
        return empleadoService.update(id, request);
    }

    @PutMapping("/{id}/acceso")
    @Operation(summary = "Crea o rehace la cuenta del operario (usuario y contrasena)")
    public EmpleadoResponse grantAccess(@PathVariable Long id, @Valid @RequestBody AccesoRequest request) {
        return empleadoService.grantAccess(id, request);
    }

    @DeleteMapping("/{id}/acceso")
    @Operation(summary = "Bloquea la cuenta del operario")
    public EmpleadoResponse revokeAccess(@PathVariable Long id) {
        return empleadoService.revokeAccess(id);
    }
}
