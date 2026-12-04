package com.cleaningmanager.parte;

import com.cleaningmanager.common.BusinessRuleException;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.security.AppUserDetails;
import com.cleaningmanager.user.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Subida y lectura de fotos de partes.
 *
 * <p>No se fia del Content-Type que manda el navegador: mira los primeros bytes del fichero
 * (la "firma" del formato) para comprobar que de verdad es una imagen JPEG, PNG o WebP. Asi
 * nadie puede colar, por ejemplo, un HTML con extension .jpg que luego se sirva desde aqui.</p>
 */
@Service
@Transactional(readOnly = true)
public class FotoService {

    static final int MAX_FOTOS_POR_PARTE = 5;
    static final int MAX_BYTES = 5 * 1024 * 1024;

    private final ParteFotoRepository fotoRepository;
    private final ParteRepository parteRepository;

    public FotoService(ParteFotoRepository fotoRepository, ParteRepository parteRepository) {
        this.fotoRepository = fotoRepository;
        this.parteRepository = parteRepository;
    }

    /** Ids de las fotos de cada parte, para incluirlos en los listados. */
    public Map<Long, List<Long>> fotosPorParte(Collection<Long> parteIds) {
        if (parteIds.isEmpty()) {
            return Map.of();
        }
        return fotoRepository.findInfoByParteIds(parteIds).stream()
                .collect(Collectors.groupingBy(ParteFotoRepository.FotoInfo::getParteId,
                        Collectors.mapping(ParteFotoRepository.FotoInfo::getId, Collectors.toList())));
    }

    @Transactional
    public Long subir(Long parteId, MultipartFile fichero, AppUserDetails usuario) {
        Parte parte = parteVisible(parteId, usuario);
        if (fotoRepository.countByParteId(parteId) >= MAX_FOTOS_POR_PARTE) {
            throw new BusinessRuleException("Como mucho " + MAX_FOTOS_POR_PARTE + " fotos por parte");
        }
        byte[] datos = leer(fichero);
        if (datos.length == 0 || datos.length > MAX_BYTES) {
            throw new BusinessRuleException("La foto esta vacia o pesa mas de 5 MB");
        }
        String tipo = Formato.detectar(datos);
        if (tipo == null) {
            throw new BusinessRuleException("El fichero no es una imagen JPEG, PNG o WebP");
        }
        return fotoRepository.save(new ParteFoto(parte, tipo, datos, usuario.id())).getId();
    }

    public ParteFoto leer(Long fotoId, AppUserDetails usuario) {
        ParteFoto foto = fotoRepository.findById(fotoId)
                .orElseThrow(() -> ResourceNotFoundException.of("la foto", fotoId));
        // Comprueba el acceso a traves del parte: mismo criterio y mismo 404 que el resto.
        parteVisible(foto.getParte().getId(), usuario);
        return foto;
    }

    /**
     * La oficina ve todos los partes; un operario, solo los suyos. A los demas se responde 404
     * y no 403, para no confirmar que ese parte existe.
     */
    private Parte parteVisible(Long parteId, AppUserDetails usuario) {
        Parte parte = parteRepository.findById(parteId)
                .orElseThrow(() -> ResourceNotFoundException.of("el parte", parteId));
        if (!usuario.hasRole(Role.ADMIN) && !parte.esDe(usuario.id())) {
            throw ResourceNotFoundException.of("el parte", parteId);
        }
        return parte;
    }

    private static byte[] leer(MultipartFile fichero) {
        try {
            return fichero.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Formatos admitidos, reconocidos por su firma de bytes. */
    enum Formato {
        JPEG("image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
        PNG("image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});

        private final String mime;
        private final byte[] firma;

        Formato(String mime, byte[] firma) {
            this.mime = mime;
            this.firma = firma;
        }

        static String detectar(byte[] datos) {
            for (Formato formato : values()) {
                if (datos.length >= formato.firma.length
                        && Arrays.equals(Arrays.copyOf(datos, formato.firma.length), formato.firma)) {
                    return formato.mime;
                }
            }
            // WebP: "RIFF" + 4 bytes de tamano + "WEBP"
            if (datos.length >= 12 && new String(datos, 0, 4).equals("RIFF") && new String(datos, 8, 4).equals("WEBP")) {
                return "image/webp";
            }
            return null;
        }
    }
}
