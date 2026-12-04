package com.cleaningmanager.empleado;

import com.cleaningmanager.common.ConflictException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.empleado.dto.AccesoRequest;
import com.cleaningmanager.empleado.dto.EmpleadoRequest;
import com.cleaningmanager.empleado.dto.EmpleadoResponse;
import com.cleaningmanager.user.Role;
import com.cleaningmanager.user.User;
import com.cleaningmanager.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpleadoService(EmpleadoRepository empleadoRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<EmpleadoResponse> list() {
        return empleadoRepository.findAllByOrderByActivoDescNombreAscApellidosAsc().stream()
                .map(EmpleadoResponse::from)
                .toList();
    }

    public EmpleadoResponse get(Long id) {
        return EmpleadoResponse.from(require(id));
    }

    @Transactional
    public EmpleadoResponse create(EmpleadoRequest request) {
        String dni = Texts.normalizeDocument(request.dni());
        if (dni != null && empleadoRepository.existsByDniIgnoreCase(dni)) {
            throw new ConflictException("Ya hay un empleado con el DNI " + dni);
        }
        Empleado empleado = new Empleado(
                request.nombre().trim(), request.apellidos().trim(), request.telefono().trim(), request.fechaAlta());
        apply(empleado, request, dni);
        return EmpleadoResponse.from(empleadoRepository.save(empleado));
    }

    @Transactional
    public EmpleadoResponse update(Long id, EmpleadoRequest request) {
        Empleado empleado = require(id);
        String dni = Texts.normalizeDocument(request.dni());
        if (dni != null && empleadoRepository.existsByDniIgnoreCaseAndIdNot(dni, id)) {
            throw new ConflictException("Ya hay otro empleado con el DNI " + dni);
        }
        empleado.setNombre(request.nombre().trim());
        empleado.setApellidos(request.apellidos().trim());
        empleado.setTelefono(request.telefono().trim());
        empleado.setFechaAlta(request.fechaAlta());
        apply(empleado, request, dni);
        return EmpleadoResponse.from(empleadoRepository.saveAndFlush(empleado));
    }

    /**
     * Crea la cuenta del operario o, si ya tenia, le cambia usuario y contrasena (p. ej. porque
     * la ha olvidado). La cuenta queda activa si el empleado lo esta.
     */
    @Transactional
    public EmpleadoResponse grantAccess(Long id, AccesoRequest request) {
        Empleado empleado = require(id);
        String username = request.username().trim();
        User user = empleado.getUser();

        boolean usernameTaken = userRepository.findByUsernameIgnoreCase(username)
                .filter(other -> user == null || !other.getId().equals(user.getId()))
                .isPresent();
        if (usernameTaken) {
            throw new ConflictException("El usuario '" + username + "' ya existe");
        }

        String hash = passwordEncoder.encode(request.password());
        if (user == null) {
            User created = userRepository.save(new User(username, hash, empleado.getNombreCompleto(), Role.OPERARIO));
            empleado.setUser(created);
        } else {
            user.setUsername(username);
            user.setPasswordHash(hash);
        }
        empleado.getUser().setEnabled(empleado.isActivo());
        return EmpleadoResponse.from(empleadoRepository.saveAndFlush(empleado));
    }

    /** Bloquea la cuenta sin borrarla: el historial de partes sigue apuntando al empleado. */
    @Transactional
    public EmpleadoResponse revokeAccess(Long id) {
        Empleado empleado = require(id);
        if (empleado.getUser() != null) {
            empleado.getUser().setEnabled(false);
        }
        return EmpleadoResponse.from(empleado);
    }

    private void apply(Empleado empleado, EmpleadoRequest request, String dni) {
        empleado.setDni(dni);
        empleado.setActivo(request.activo());
        empleado.setNotas(Texts.trimToNull(request.notas()));
        // Dar de baja a un empleado le corta tambien el acceso a la aplicacion.
        if (!request.activo() && empleado.getUser() != null) {
            empleado.getUser().setEnabled(false);
        }
    }

    Empleado require(Long id) {
        return empleadoRepository.findWithUserById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("el empleado", id));
    }
}
