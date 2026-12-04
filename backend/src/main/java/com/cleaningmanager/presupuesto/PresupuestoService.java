package com.cleaningmanager.presupuesto;

import com.cleaningmanager.cliente.ClienteService;
import com.cleaningmanager.common.Numeracion;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.contrato.Contrato;
import com.cleaningmanager.contrato.ContratoRepository;
import com.cleaningmanager.contrato.ContratoService;
import com.cleaningmanager.presupuesto.dto.AceptarPresupuestoRequest;
import com.cleaningmanager.presupuesto.dto.PresupuestoRequest;
import com.cleaningmanager.presupuesto.dto.PresupuestoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Year;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PresupuestoService {

    private final PresupuestoRepository presupuestoRepository;
    private final ClienteService clienteService;
    private final ContratoService contratoService;
    private final ContratoRepository contratoRepository;
    private final Clock clock;

    public PresupuestoService(PresupuestoRepository presupuestoRepository,
                              ClienteService clienteService,
                              ContratoService contratoService,
                              ContratoRepository contratoRepository,
                              Clock clock) {
        this.presupuestoRepository = presupuestoRepository;
        this.clienteService = clienteService;
        this.contratoService = contratoService;
        this.contratoRepository = contratoRepository;
        this.clock = clock;
    }

    public List<PresupuestoResponse> search(Long clienteId, EstadoPresupuesto estado) {
        return presupuestoRepository.search(clienteId, estado).stream().map(PresupuestoResponse::summary).toList();
    }

    public PresupuestoResponse get(Long id) {
        return detail(require(id));
    }

    @Transactional
    public PresupuestoResponse create(PresupuestoRequest request) {
        String prefijo = Numeracion.prefijo("P", Year.now(clock));
        String numero = Numeracion.siguiente(prefijo, presupuestoRepository.findUltimoCorrelativo(prefijo));
        Presupuesto presupuesto = new Presupuesto(numero, clienteService.require(request.clienteId()));
        apply(presupuesto, request);
        return detail(presupuestoRepository.save(presupuesto));
    }

    @Transactional
    public PresupuestoResponse update(Long id, PresupuestoRequest request) {
        Presupuesto presupuesto = require(id);
        apply(presupuesto, request);
        return detail(presupuestoRepository.saveAndFlush(presupuesto));
    }

    @Transactional
    public PresupuestoResponse enviar(Long id) {
        Presupuesto presupuesto = require(id);
        presupuesto.marcarEnviado();
        return detail(presupuesto);
    }

    @Transactional
    public PresupuestoResponse rechazar(Long id) {
        Presupuesto presupuesto = require(id);
        presupuesto.rechazar();
        return detail(presupuesto);
    }

    /** Acepta el presupuesto y crea el contrato con sus mismos trabajos y precio. */
    @Transactional
    public PresupuestoResponse aceptar(Long id, AceptarPresupuestoRequest request) {
        Presupuesto presupuesto = require(id);
        presupuesto.aceptar();
        Contrato contrato = contratoService.createFromPresupuesto(presupuesto, request.fechaFirma(), request.fechaInicio());
        return PresupuestoResponse.detail(presupuesto, contrato.getId());
    }

    private void apply(Presupuesto presupuesto, PresupuestoRequest request) {
        presupuesto.modificar(clienteService.require(request.clienteId()), request.fecha(),
                request.importeMensual(), Texts.trimToNull(request.notas()), request.lineas());
    }

    private PresupuestoResponse detail(Presupuesto presupuesto) {
        Long contratoId = presupuesto.getEstado() == EstadoPresupuesto.ACEPTADO
                ? contratoRepository.findByPresupuestoId(presupuesto.getId()).map(Contrato::getId).orElse(null)
                : null;
        return PresupuestoResponse.detail(presupuesto, contratoId);
    }

    private Presupuesto require(Long id) {
        return presupuestoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("el presupuesto", id));
    }
}
