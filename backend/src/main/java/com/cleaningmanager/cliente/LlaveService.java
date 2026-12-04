package com.cleaningmanager.cliente;

import com.cleaningmanager.cliente.dto.EntregaLlaveRequest;
import com.cleaningmanager.cliente.dto.LlaveRequest;
import com.cleaningmanager.cliente.dto.LlaveResponse;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.empleado.Empleado;
import com.cleaningmanager.empleado.EmpleadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Control de llaves: quien tiene la llave de cada cliente en cada momento. */
@Service
@Transactional(readOnly = true)
public class LlaveService {

    private final LlaveRepository llaveRepository;
    private final ClienteService clienteService;
    private final EmpleadoRepository empleadoRepository;
    private final Clock clock;

    public LlaveService(LlaveRepository llaveRepository,
                        ClienteService clienteService,
                        EmpleadoRepository empleadoRepository,
                        Clock clock) {
        this.llaveRepository = llaveRepository;
        this.clienteService = clienteService;
        this.empleadoRepository = empleadoRepository;
        this.clock = clock;
    }

    public List<LlaveResponse> byCliente(Long clienteId) {
        clienteService.require(clienteId);
        return llaveRepository.findByClienteIdOrderByEtiqueta(clienteId).stream().map(LlaveResponse::from).toList();
    }

    public List<LlaveResponse> byEmpleado(Long empleadoId) {
        return llaveRepository.findByEmpleadoIdOrderByClienteNombre(empleadoId).stream()
                .map(LlaveResponse::from).toList();
    }

    @Transactional
    public LlaveResponse create(Long clienteId, LlaveRequest request) {
        Cliente cliente = clienteService.require(clienteId);
        Llave llave = new Llave(cliente, request.etiqueta().trim(), Texts.trimToNull(request.descripcion()));
        return LlaveResponse.from(llaveRepository.save(llave));
    }

    @Transactional
    public LlaveResponse update(Long id, LlaveRequest request) {
        Llave llave = require(id);
        llave.setEtiqueta(request.etiqueta().trim());
        llave.setDescripcion(Texts.trimToNull(request.descripcion()));
        return LlaveResponse.from(llave);
    }

    @Transactional
    public LlaveResponse entregar(Long id, EntregaLlaveRequest request) {
        Llave llave = require(id);
        Empleado empleado = empleadoRepository.findById(request.empleadoId())
                .orElseThrow(() -> ResourceNotFoundException.of("el empleado", request.empleadoId()));
        if (!empleado.isActivo()) {
            throw new BusinessRuleException("No se puede entregar una llave a un empleado dado de baja");
        }
        llave.entregarA(empleado, request.fecha() != null ? request.fecha() : LocalDate.now(clock));
        return LlaveResponse.from(llave);
    }

    @Transactional
    public LlaveResponse devolver(Long id) {
        Llave llave = require(id);
        llave.devolver();
        return LlaveResponse.from(llave);
    }

    @Transactional
    public void delete(Long id) {
        llaveRepository.delete(require(id));
    }

    private Llave require(Long id) {
        return llaveRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("la llave", id));
    }
}
