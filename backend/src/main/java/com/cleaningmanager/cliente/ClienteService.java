package com.cleaningmanager.cliente;

import com.cleaningmanager.cliente.dto.ClienteRef;
import com.cleaningmanager.cliente.dto.ClienteRequest;
import com.cleaningmanager.cliente.dto.ClienteResponse;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.ConflictException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    /** CIF, NIF o NIE ya normalizados: 8 o 9 caracteres alfanumericos. */
    private static final Pattern DOCUMENTO = Pattern.compile("^[A-Z0-9]{8,9}$");

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteRef> search(String q, boolean soloActivos) {
        return clienteRepository.search(Texts.trimToNull(q), soloActivos).stream()
                .map(ClienteRef::of)
                .toList();
    }

    public ClienteResponse get(Long id) {
        return ClienteResponse.from(require(id));
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        String cif = validCif(request.cif());
        if (clienteRepository.existsByCifIgnoreCase(cif)) {
            throw new ConflictException("Ya hay un cliente con el CIF " + cif);
        }
        Cliente cliente = new Cliente(request.nombre().trim(), cif, request.tipo(),
                request.direccion().trim(), request.poblacion().trim());
        apply(cliente, request);
        return ClienteResponse.from(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse update(Long id, ClienteRequest request) {
        Cliente cliente = require(id);
        String cif = validCif(request.cif());
        if (clienteRepository.existsByCifIgnoreCaseAndIdNot(cif, id)) {
            throw new ConflictException("Ya hay otro cliente con el CIF " + cif);
        }
        cliente.setNombre(request.nombre().trim());
        cliente.setCif(cif);
        cliente.setTipo(request.tipo());
        cliente.setDireccion(request.direccion().trim());
        cliente.setPoblacion(request.poblacion().trim());
        apply(cliente, request);
        return ClienteResponse.from(clienteRepository.saveAndFlush(cliente));
    }

    private static String validCif(String raw) {
        String cif = Texts.normalizeDocument(raw);
        if (cif == null || !DOCUMENTO.matcher(cif).matches()) {
            throw new BusinessRuleException("El CIF/NIF '" + raw + "' no tiene un formato valido");
        }
        return cif;
    }

    private static void apply(Cliente c, ClienteRequest r) {
        c.setCodigoPostal(Texts.trimToNull(r.codigoPostal()));
        c.setAdministradorNombre(Texts.trimToNull(r.administradorNombre()));
        c.setAdministradorTelefono(Texts.trimToNull(r.administradorTelefono()));
        c.setAdministradorEmail(Texts.trimToNull(r.administradorEmail()));
        c.setContactoNombre(Texts.trimToNull(r.contactoNombre()));
        c.setContactoCargo(Texts.trimToNull(r.contactoCargo()));
        c.setContactoTelefono(Texts.trimToNull(r.contactoTelefono()));
        c.setContactoEmail(Texts.trimToNull(r.contactoEmail()));
        c.setInstruccionesAcceso(Texts.trimToNull(r.instruccionesAcceso()));
        c.setTieneAlarma(r.tieneAlarma());
        c.setActivo(r.activo());
        c.setNotas(Texts.trimToNull(r.notas()));
    }

    public Cliente require(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("el cliente", id));
    }
}
