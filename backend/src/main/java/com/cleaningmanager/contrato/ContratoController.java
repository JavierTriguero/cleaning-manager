package com.cleaningmanager.contrato;

import com.cleaningmanager.contrato.dto.ContratoRequest;
import com.cleaningmanager.contrato.dto.ContratoResponse;
import com.cleaningmanager.contrato.dto.FinalizarContratoRequest;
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
@RequestMapping("/api/contratos")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Contratos", description = "Contratos firmados y sus trabajos recurrentes")
public class ContratoController {

    private final ContratoService contratoService;

    public ContratoController(ContratoService contratoService) {
        this.contratoService = contratoService;
    }

    @GetMapping
    public List<ContratoResponse> search(@RequestParam(required = false) Long clienteId,
                                         @RequestParam(required = false) EstadoContrato estado) {
        return contratoService.search(clienteId, estado);
    }

    @GetMapping("/{id}")
    public ContratoResponse get(@PathVariable Long id) {
        return contratoService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Da de alta un contrato sin presupuesto previo")
    public ContratoResponse create(@Valid @RequestBody ContratoRequest request) {
        return contratoService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifica el contrato y rehace sus partes pendientes desde hoy")
    public ContratoResponse update(@PathVariable Long id, @Valid @RequestBody ContratoRequest request) {
        return contratoService.update(id, request);
    }

    @PostMapping("/{id}/finalizacion")
    @Operation(summary = "Finaliza el contrato y borra sus partes pendientes posteriores")
    public ContratoResponse finalizar(@PathVariable Long id, @Valid @RequestBody FinalizarContratoRequest request) {
        return contratoService.finalizar(id, request.fechaFin());
    }
}
