package com.cleaningmanager.parte;

import com.cleaningmanager.cliente.ClienteService;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.empleado.Empleado;
import com.cleaningmanager.empleado.EmpleadoRepository;
import com.cleaningmanager.parte.dto.ParteRequest;
import com.cleaningmanager.parte.dto.ParteResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ParteService {

    /** Una consulta de partes cubre como mucho un trimestre largo. */
    private static final int MAX_DIAS_CONSULTA = 93;

    private final ParteRepository parteRepository;
    private final ClienteService clienteService;
    private final EmpleadoRepository empleadoRepository;
    private final FotoService fotoService;

    public ParteService(ParteRepository parteRepository,
                        ClienteService clienteService,
                        EmpleadoRepository empleadoRepository,
                        FotoService fotoService) {
        this.parteRepository = parteRepository;
        this.clienteService = clienteService;
        this.empleadoRepository = empleadoRepository;
        this.fotoService = fotoService;
    }

    public List<ParteResponse> search(LocalDate desde, LocalDate hasta, Long clienteId, Long empleadoId,
                                      EstadoParte estado) {
        if (hasta.isBefore(desde) || ChronoUnit.DAYS.between(desde, hasta) >= MAX_DIAS_CONSULTA) {
            throw new BusinessRuleException("El rango de fechas no es valido (maximo " + MAX_DIAS_CONSULTA + " dias)");
        }
        List<Parte> partes = parteRepository.search(desde, hasta, clienteId, empleadoId, estado);
        Map<Long, List<Long>> fotos = fotoService.fotosPorParte(partes.stream().map(Parte::getId).toList());
        return partes.stream()
                .map(p -> ParteResponse.from(p, fotos.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    public ParteResponse get(Long id) {
        return conFotos(require(id));
    }

    @Transactional
    public ParteResponse create(ParteRequest request) {
        Parte parte = Parte.puntual(request.fecha(), clienteService.require(request.clienteId()),
                request.descripcion().trim());
        applyPlanificacion(parte, request);
        return conFotos(parteRepository.save(parte));
    }

    @Transactional
    public ParteResponse update(Long id, ParteRequest request) {
        Parte parte = require(id);
        parte.setFecha(request.fecha());
        parte.setCliente(clienteService.require(request.clienteId()));
        parte.setDescripcion(request.descripcion().trim());
        applyPlanificacion(parte, request);
        parte.registrarEjecucion(
                request.estado() == null ? parte.getEstado() : request.estado(),
                request.horaInicioReal(), request.horaFinReal(),
                Texts.trimToNull(request.trabajosRealizados()), Texts.trimToNull(request.incidencia()));
        return conFotos(parteRepository.saveAndFlush(parte));
    }

    /**
     * Solo se borran partes que no se han llegado a trabajar. Para un parte recurrente que no
     * se va a hacer es mejor cancelarlo: si se borra, generar la semana otra vez lo recrearia.
     */
    @Transactional
    public void delete(Long id) {
        Parte parte = require(id);
        if (parte.getEstado() != EstadoParte.PENDIENTE && parte.getEstado() != EstadoParte.CANCELADO) {
            throw new BusinessRuleException("Solo se pueden borrar partes pendientes o cancelados");
        }
        parteRepository.delete(parte);
    }

    private ParteResponse conFotos(Parte parte) {
        return ParteResponse.from(parte, fotoService.fotosPorParte(List.of(parte.getId())).getOrDefault(parte.getId(), List.of()));
    }

    private void applyPlanificacion(Parte parte, ParteRequest request) {
        parte.setEmpleado(request.empleadoId() == null ? null : requireEmpleado(request.empleadoId()));
        parte.setHoraPrevista(request.horaPrevista());
        parte.setDuracionMinutos(request.duracionMinutos());
    }

    private Empleado requireEmpleado(Long id) {
        return empleadoRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("el empleado", id));
    }

    private Parte require(Long id) {
        return parteRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("el parte", id));
    }
}
