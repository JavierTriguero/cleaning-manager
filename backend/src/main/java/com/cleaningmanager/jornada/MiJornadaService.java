package com.cleaningmanager.jornada;

import com.cleaningmanager.cliente.LlaveService;
import com.cleaningmanager.cliente.dto.LlaveResponse;
import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.common.Texts;
import com.cleaningmanager.empleado.Empleado;
import com.cleaningmanager.empleado.EmpleadoRepository;
import com.cleaningmanager.jornada.dto.FinalizarRequest;
import com.cleaningmanager.jornada.dto.MiParteResponse;
import com.cleaningmanager.parte.FotoService;
import com.cleaningmanager.parte.Parte;
import com.cleaningmanager.parte.ParteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Lo que hace el operario desde el movil: ver sus partes, fichar y reportar incidencias.
 *
 * <p>Todo se resuelve a partir del usuario del token: el operario nunca dice "soy el empleado
 * 7", asi que no puede ver ni tocar partes ajenos aunque cambie los ids de la URL.</p>
 */
@Service
@Transactional(readOnly = true)
public class MiJornadaService {

    /** Puede consultar algunos dias atras (para cerrar un parte olvidado) y la semana siguiente. */
    static final int DIAS_ATRAS = 7;
    static final int DIAS_ADELANTE = 7;

    private final EmpleadoRepository empleadoRepository;
    private final ParteRepository parteRepository;
    private final FotoService fotoService;
    private final LlaveService llaveService;
    private final Clock clock;

    public MiJornadaService(EmpleadoRepository empleadoRepository,
                            ParteRepository parteRepository,
                            FotoService fotoService,
                            LlaveService llaveService,
                            Clock clock) {
        this.empleadoRepository = empleadoRepository;
        this.parteRepository = parteRepository;
        this.fotoService = fotoService;
        this.llaveService = llaveService;
        this.clock = clock;
    }

    public List<MiParteResponse> misPartes(Long userId, LocalDate fecha) {
        LocalDate hoy = LocalDate.now(clock);
        LocalDate dia = fecha == null ? hoy : fecha;
        if (dia.isBefore(hoy.minusDays(DIAS_ATRAS)) || dia.isAfter(hoy.plusDays(DIAS_ADELANTE))) {
            throw new BusinessRuleException("Solo puedes consultar la semana anterior y la siguiente");
        }
        Empleado yo = empleadoDe(userId);
        List<Parte> partes = parteRepository.search(dia, dia, null, yo.getId(), null);
        Map<Long, List<Long>> fotos = fotoService.fotosPorParte(partes.stream().map(Parte::getId).toList());
        return partes.stream()
                .map(p -> MiParteResponse.from(p, fotos.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    public List<LlaveResponse> misLlaves(Long userId) {
        return llaveService.byEmpleado(empleadoDe(userId).getId());
    }

    @Transactional
    public MiParteResponse iniciar(Long userId, Long parteId) {
        Parte parte = miParte(userId, parteId);
        parte.iniciar(ahora());
        return respuesta(parte);
    }

    @Transactional
    public MiParteResponse finalizar(Long userId, Long parteId, FinalizarRequest request) {
        Parte parte = miParte(userId, parteId);
        parte.finalizar(ahora(), Texts.trimToNull(request.trabajosRealizados()), request.horaInicio());
        return respuesta(parte);
    }

    @Transactional
    public MiParteResponse incidencia(Long userId, Long parteId, String descripcion) {
        Parte parte = miParte(userId, parteId);
        parte.reportarIncidencia(ahora(), Texts.trimToNull(descripcion));
        return respuesta(parte);
    }

    /** Hora local de la empresa, sin segundos: es lo que se apunta en una hoja de firmas. */
    private LocalTime ahora() {
        return LocalTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
    }

    private MiParteResponse respuesta(Parte parte) {
        parteRepository.flush();
        List<Long> fotos = fotoService.fotosPorParte(List.of(parte.getId())).getOrDefault(parte.getId(), List.of());
        return MiParteResponse.from(parte, fotos);
    }

    /** El parte, solo si es del operario. A cualquier otro se le responde 404. */
    private Parte miParte(Long userId, Long parteId) {
        return parteRepository.findById(parteId)
                .filter(p -> p.esDe(userId))
                .orElseThrow(() -> ResourceNotFoundException.of("el parte", parteId));
    }

    private Empleado empleadoDe(Long userId) {
        return empleadoRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tu usuario no esta vinculado a ningun empleado"));
    }
}
