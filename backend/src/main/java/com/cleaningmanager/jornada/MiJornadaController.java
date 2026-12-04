package com.cleaningmanager.jornada;

import com.cleaningmanager.cliente.dto.LlaveResponse;
import com.cleaningmanager.jornada.dto.FinalizarRequest;
import com.cleaningmanager.jornada.dto.IncidenciaRequest;
import com.cleaningmanager.jornada.dto.MiParteResponse;
import com.cleaningmanager.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/mi-jornada")
@PreAuthorize("hasRole('OPERARIO')")
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Mi jornada", description = "La app del operario: sus partes, fichar e incidencias")
public class MiJornadaController {

    private final MiJornadaService service;

    public MiJornadaController(MiJornadaService service) {
        this.service = service;
    }

    @GetMapping("/partes")
    @Operation(summary = "Mis partes de un dia (hoy si no se indica)")
    public List<MiParteResponse> misPartes(@AuthenticationPrincipal AppUserDetails yo,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.misPartes(yo.id(), fecha);
    }

    @GetMapping("/llaves")
    @Operation(summary = "Llaves que tengo en mi poder")
    public List<LlaveResponse> misLlaves(@AuthenticationPrincipal AppUserDetails yo) {
        return service.misLlaves(yo.id());
    }

    @PostMapping("/partes/{id}/inicio")
    @Operation(summary = "Empiezo el trabajo: apunta la hora de entrada")
    public MiParteResponse iniciar(@AuthenticationPrincipal AppUserDetails yo, @PathVariable Long id) {
        return service.iniciar(yo.id(), id);
    }

    @PostMapping("/partes/{id}/fin")
    @Operation(summary = "Termino el trabajo: apunta la hora de salida y lo realizado")
    public MiParteResponse finalizar(@AuthenticationPrincipal AppUserDetails yo, @PathVariable Long id,
                                     @Valid @RequestBody FinalizarRequest request) {
        return service.finalizar(yo.id(), id, request);
    }

    @PostMapping("/partes/{id}/incidencia")
    @Operation(summary = "No se ha podido hacer (o no entero): describe que ha pasado")
    public MiParteResponse incidencia(@AuthenticationPrincipal AppUserDetails yo, @PathVariable Long id,
                                      @Valid @RequestBody IncidenciaRequest request) {
        return service.incidencia(yo.id(), id, request.descripcion());
    }
}
