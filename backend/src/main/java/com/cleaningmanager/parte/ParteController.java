package com.cleaningmanager.parte;

import com.cleaningmanager.parte.dto.GenerarPartesRequest;
import com.cleaningmanager.parte.dto.GenerarPartesResponse;
import com.cleaningmanager.parte.dto.ParteRequest;
import com.cleaningmanager.parte.dto.ParteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/partes")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Partes de trabajo", description = "Planificacion diaria y registro de lo realizado")
public class ParteController {

    private final ParteService parteService;
    private final PlanificadorPartes planificador;

    public ParteController(ParteService parteService, PlanificadorPartes planificador) {
        this.parteService = parteService;
        this.planificador = planificador;
    }

    @GetMapping
    @Operation(summary = "Partes entre dos fechas (incluidas), con filtros opcionales")
    public List<ParteResponse> search(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long empleadoId,
            @RequestParam(required = false) EstadoParte estado) {
        return parteService.search(desde, hasta, clienteId, empleadoId, estado);
    }

    @GetMapping("/{id}")
    public ParteResponse get(@PathVariable Long id) {
        return parteService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un parte puntual (sin contrato)")
    public ParteResponse create(@Valid @RequestBody ParteRequest request) {
        return parteService.create(request);
    }

    @PutMapping("/{id}")
    public ParteResponse update(@PathVariable Long id, @Valid @RequestBody ParteRequest request) {
        return parteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        parteService.delete(id);
    }

    @PostMapping("/generacion")
    @Operation(summary = "Genera los partes de los contratos en vigor para un rango de fechas")
    public GenerarPartesResponse generar(@Valid @RequestBody GenerarPartesRequest request) {
        return new GenerarPartesResponse(planificador.generar(request.desde(), request.hasta()));
    }
}
