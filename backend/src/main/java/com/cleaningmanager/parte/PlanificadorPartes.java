package com.cleaningmanager.parte;

import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.contrato.Contrato;
import com.cleaningmanager.contrato.ContratoLinea;
import com.cleaningmanager.contrato.ContratoRepository;
import com.cleaningmanager.empleado.Empleado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Convierte los contratos en partes de trabajo concretos para un rango de fechas.
 *
 * <p>Es idempotente: generar dos veces la misma semana no duplica nada, porque antes de crear
 * un parte comprueba si ya existe uno para esa linea y ese dia (y la base de datos lo
 * garantiza con un indice unico). Por eso un parte cancelado no se vuelve a crear.</p>
 */
@Service
public class PlanificadorPartes {

    /** Tope para no generar por error miles de partes de golpe. */
    static final int MAX_DIAS = 92;

    private final ContratoRepository contratoRepository;
    private final ParteRepository parteRepository;

    public PlanificadorPartes(ContratoRepository contratoRepository, ParteRepository parteRepository) {
        this.contratoRepository = contratoRepository;
        this.parteRepository = parteRepository;
    }

    /** Genera los partes de todos los contratos en vigor. Devuelve cuantos ha creado. */
    @Transactional
    public int generar(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        return generar(contratoRepository.findVigentesEntre(desde, hasta), desde, hasta);
    }

    /** Genera los partes de un solo contrato (tras editarlo, por ejemplo). */
    @Transactional
    public int generar(Contrato contrato, LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        return generar(List.of(contrato), desde, hasta);
    }

    private int generar(List<Contrato> contratos, LocalDate desde, LocalDate hasta) {
        List<Long> lineaIds = contratos.stream()
                .flatMap(c -> c.getLineas().stream())
                .map(ContratoLinea::getId)
                .toList();
        if (lineaIds.isEmpty()) {
            return 0;
        }

        Set<String> yaExisten = new HashSet<>();
        for (ParteRepository.LineaFecha lf : parteRepository.findLineaFechas(lineaIds, desde, hasta)) {
            yaExisten.add(clave(lf.getLineaId(), lf.getFecha()));
        }

        List<Parte> nuevos = new ArrayList<>();
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            for (Contrato contrato : contratos) {
                if (!contrato.vigenteEl(dia)) {
                    continue;
                }
                for (ContratoLinea linea : contrato.getLineas()) {
                    if (linea.tocaEl(dia.getDayOfWeek()) && !yaExisten.contains(clave(linea.getId(), dia))) {
                        nuevos.add(Parte.recurrente(dia, contrato.getCliente(), linea.getId(),
                                linea.getDescripcion(), linea.getHoraInicio(), linea.getDuracionMinutos(),
                                operarioDisponible(linea.getEmpleado())));
                    }
                }
            }
        }
        parteRepository.saveAll(nuevos);
        return nuevos.size();
    }

    /** Un operario dado de baja no recibe partes: quedan sin asignar para que se vea. */
    private static Empleado operarioDisponible(Empleado empleado) {
        return empleado != null && empleado.isActivo() ? empleado : null;
    }

    private static String clave(Long lineaId, LocalDate fecha) {
        return lineaId + "@" + fecha;
    }

    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new BusinessRuleException("La fecha final es anterior a la inicial");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) + 1 > MAX_DIAS) {
            throw new BusinessRuleException("Como mucho se pueden generar " + MAX_DIAS + " dias de una vez");
        }
    }
}
