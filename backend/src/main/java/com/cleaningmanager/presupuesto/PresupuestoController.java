package com.cleaningmanager.presupuesto;

import com.cleaningmanager.presupuesto.dto.AceptarPresupuestoRequest;
import com.cleaningmanager.presupuesto.dto.PresupuestoRequest;
import com.cleaningmanager.presupuesto.dto.PresupuestoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/presupuestos")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Presupuestos", description = "Ofertas a clientes; al aceptarlas se convierten en contrato")
public class PresupuestoController {

    private final PresupuestoService presupuestoService;

    public PresupuestoController(PresupuestoService presupuestoService) {
        this.presupuestoService = presupuestoService;
    }

    @GetMapping
    public List<PresupuestoResponse> search(@RequestParam(required = false) Long clienteId,
                                            @RequestParam(required = false) EstadoPresupuesto estado) {
        return presupuestoService.search(clienteId, estado);
    }

    @GetMapping("/{id}")
    public PresupuestoResponse get(@PathVariable Long id) {
        return presupuestoService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PresupuestoResponse create(@Valid @RequestBody PresupuestoRequest request) {
        return presupuestoService.create(request);
    }

    @PutMapping("/{id}")
    public PresupuestoResponse update(@PathVariable Long id, @Valid @RequestBody PresupuestoRequest request) {
        return presupuestoService.update(id, request);
    }

    @PostMapping("/{id}/envio")
    @Operation(summary = "Marca el presupuesto como enviado al cliente")
    public PresupuestoResponse enviar(@PathVariable Long id) {
        return presupuestoService.enviar(id);
    }

    @PostMapping("/{id}/rechazo")
    public PresupuestoResponse rechazar(@PathVariable Long id) {
        return presupuestoService.rechazar(id);
    }

    @PostMapping("/{id}/aceptacion")
    @Operation(summary = "Acepta el presupuesto y crea el contrato")
    public PresupuestoResponse aceptar(@PathVariable Long id, @Valid @RequestBody AceptarPresupuestoRequest request) {
        return presupuestoService.aceptar(id, request);
    }
}
