package com.cleaningmanager.contrato;

import com.cleaningmanager.cliente.Cliente;
import com.cleaningmanager.cliente.ClienteService;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.Numeracion;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.contrato.dto.ContratoRequest;
import com.cleaningmanager.contrato.dto.ContratoResponse;
import com.cleaningmanager.empleado.Empleado;
import com.cleaningmanager.empleado.EmpleadoRepository;
import com.cleaningmanager.parte.ParteRepository;
import com.cleaningmanager.parte.PlanificadorPartes;
import com.cleaningmanager.presupuesto.Presupuesto;
import com.cleaningmanager.trabajo.LineaTrabajoDatos;
import com.cleaningmanager.trabajo.LineaTrabajoRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ClienteService clienteService;
    private final EmpleadoRepository empleadoRepository;
    private final ParteRepository parteRepository;
    private final PlanificadorPartes planificador;
    private final Clock clock;

    public ContratoService(ContratoRepository contratoRepository,
                           ClienteService clienteService,
                           EmpleadoRepository empleadoRepository,
                           ParteRepository parteRepository,
                           PlanificadorPartes planificador,
                           Clock clock) {
        this.contratoRepository = contratoRepository;
        this.clienteService = clienteService;
        this.empleadoRepository = empleadoRepository;
        this.parteRepository = parteRepository;
        this.planificador = planificador;
        this.clock = clock;
    }

    public List<ContratoResponse> search(Long clienteId, EstadoContrato estado) {
        return contratoRepository.search(clienteId, estado).stream().map(ContratoResponse::summary).toList();
    }

    public ContratoResponse get(Long id) {
        return ContratoResponse.detail(require(id));
    }

    @Transactional
    public ContratoResponse create(ContratoRequest request) {
        Cliente cliente = clienteService.require(request.clienteId());
        Contrato contrato = new Contrato(siguienteNumero(), cliente, null);
        contrato.setFechas(request.fechaFirma(), request.fechaInicio(), request.fechaFin());
        contrato.setImporteMensual(request.importeMensual());
        contrato.setNotas(Texts.trimToNull(request.notas()));
        for (LineaTrabajoRequest datos : request.lineas()) {
            rellenar(contrato.nuevaLinea(), datos, contrato.getLineas().size() - 1);
        }
        return ContratoResponse.detail(contratoRepository.save(contrato));
    }

    /**
     * Crea el contrato a partir de un presupuesto recien aceptado, copiando sus lineas. Lo
     * llama PresupuestoService dentro de su propia transaccion.
     */
    @Transactional
    public Contrato createFromPresupuesto(Presupuesto presupuesto, LocalDate fechaFirma, LocalDate fechaInicio) {
        Contrato contrato = new Contrato(siguienteNumero(), presupuesto.getCliente(), presupuesto);
        contrato.setFechas(fechaFirma, fechaInicio, null);
        contrato.setImporteMensual(presupuesto.getImporteMensual());
        contrato.setNotas(presupuesto.getNotas());
        presupuesto.getLineas().forEach(origen ->
                contrato.nuevaLinea().copiarDe(LineaTrabajoDatos.of(origen), origen.getOrden()));
        return contratoRepository.save(contrato);
    }

    /**
     * Actualiza el contrato y rehace su planificacion desde hoy.
     *
     * <p>Las lineas se emparejan por id: las que traen id se modifican, las nuevas se crean y
     * las que faltan se quitan. Despues, los partes PENDIENTES desde hoy se borran y se
     * vuelven a generar hasta donde estaban generados, para que reflejen los nuevos dias,
     * horas y operarios. Ojo: los cambios hechos a mano en esos partes pendientes se pierden.</p>
     */
    @Transactional
    public ContratoResponse update(Long id, ContratoRequest request) {
        LocalDate hoy = LocalDate.now(clock);
        LocalDate generadoHasta = parteRepository.findUltimaFechaGenerada(id);
        parteRepository.deletePendientesDeContratoDesde(id, hoy);

        Contrato contrato = require(id);
        if (contrato.getEstado() == EstadoContrato.FINALIZADO) {
            throw new BusinessRuleException("El contrato " + contrato.getNumero() + " esta finalizado");
        }
        contrato.setCliente(clienteService.require(request.clienteId()));
        contrato.setFechas(request.fechaFirma(), request.fechaInicio(), request.fechaFin());
        contrato.setImporteMensual(request.importeMensual());
        contrato.setNotas(Texts.trimToNull(request.notas()));
        sincronizarLineas(contrato, request.lineas());
        contratoRepository.saveAndFlush(contrato);

        if (generadoHasta != null && !generadoHasta.isBefore(hoy)) {
            planificador.generar(contrato, hoy, generadoHasta);
        }
        return ContratoResponse.detail(contrato);
    }

    @Transactional
    public ContratoResponse finalizar(Long id, LocalDate fechaFin) {
        Contrato contrato = require(id);
        contrato.finalizar(fechaFin);
        parteRepository.deletePendientesDeContratoDesde(id, fechaFin.plusDays(1));
        return ContratoResponse.detail(contrato);
    }

    private void sincronizarLineas(Contrato contrato, List<LineaTrabajoRequest> lineas) {
        Map<Long, ContratoLinea> existentes = contrato.getLineas().stream()
                .collect(Collectors.toMap(ContratoLinea::getId, Function.identity()));

        List<Long> idsRecibidos = lineas.stream().map(LineaTrabajoRequest::id).filter(i -> i != null).toList();
        for (Long lineaId : idsRecibidos) {
            if (!existentes.containsKey(lineaId)) {
                throw new BusinessRuleException("La linea " + lineaId + " no pertenece a este contrato");
            }
        }
        existentes.values().stream()
                .filter(linea -> !idsRecibidos.contains(linea.getId()))
                .toList()
                .forEach(contrato::quitarLinea);

        for (int i = 0; i < lineas.size(); i++) {
            LineaTrabajoRequest datos = lineas.get(i);
            ContratoLinea linea = datos.id() == null ? contrato.nuevaLinea() : existentes.get(datos.id());
            rellenar(linea, datos, i);
        }
    }

    private void rellenar(ContratoLinea linea, LineaTrabajoRequest datos, int orden) {
        linea.copiarDe(datos, orden);
        linea.setEmpleado(datos.empleadoId() == null ? null : requireEmpleado(datos.empleadoId()));
    }

    private Empleado requireEmpleado(Long id) {
        return empleadoRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("el empleado", id));
    }

    private String siguienteNumero() {
        String prefijo = Numeracion.prefijo("C", Year.now(clock));
        return Numeracion.siguiente(prefijo, contratoRepository.findUltimoCorrelativo(prefijo));
    }

    private Contrato require(Long id) {
        return contratoRepository.findDetailById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("el contrato", id));
    }
}
