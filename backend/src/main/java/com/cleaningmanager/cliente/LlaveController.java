package com.cleaningmanager.cliente;

import com.cleaningmanager.cliente.dto.EntregaLlaveRequest;
import com.cleaningmanager.cliente.dto.LlaveRequest;
import com.cleaningmanager.cliente.dto.LlaveResponse;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Llaves", description = "Control de llaves de acceso a los clientes")
public class LlaveController {

    private final LlaveService llaveService;

    public LlaveController(LlaveService llaveService) {
        this.llaveService = llaveService;
    }

    @GetMapping("/api/clientes/{clienteId}/llaves")
    public List<LlaveResponse> byCliente(@PathVariable Long clienteId) {
        return llaveService.byCliente(clienteId);
    }

    @GetMapping("/api/empleados/{empleadoId}/llaves")
    @Operation(summary = "Llaves que tiene en su poder un empleado")
    public List<LlaveResponse> byEmpleado(@PathVariable Long empleadoId) {
        return llaveService.byEmpleado(empleadoId);
    }

    @PostMapping("/api/clientes/{clienteId}/llaves")
    @ResponseStatus(HttpStatus.CREATED)
    public LlaveResponse create(@PathVariable Long clienteId, @Valid @RequestBody LlaveRequest request) {
        return llaveService.create(clienteId, request);
    }

    @PutMapping("/api/llaves/{id}")
    public LlaveResponse update(@PathVariable Long id, @Valid @RequestBody LlaveRequest request) {
        return llaveService.update(id, request);
    }

    @PostMapping("/api/llaves/{id}/entrega")
    @Operation(summary = "Entrega la llave a un empleado")
    public LlaveResponse entregar(@PathVariable Long id, @Valid @RequestBody EntregaLlaveRequest request) {
        return llaveService.entregar(id, request);
    }

    @PostMapping("/api/llaves/{id}/devolucion")
    @Operation(summary = "La llave vuelve a la oficina")
    public LlaveResponse devolver(@PathVariable Long id) {
        return llaveService.devolver(id);
    }

    @DeleteMapping("/api/llaves/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        llaveService.delete(id);
    }
}
