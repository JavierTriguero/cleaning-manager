package com.cleaningmanager.parte;

import com.cleaningmanager.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.Map;

/** Fotos de partes. Sirve a la oficina y a los operarios; el servicio decide quien ve que. */
@RestController
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Fotos", description = "Fotos adjuntas a los partes de trabajo")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @PostMapping(path = "/api/partes/{parteId}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adjunta una foto (JPEG, PNG o WebP, maximo 5 MB) a un parte")
    public Map<String, Long> subir(@PathVariable Long parteId,
                                   @RequestParam("foto") MultipartFile foto,
                                   @AuthenticationPrincipal AppUserDetails usuario) {
        return Map.of("id", fotoService.subir(parteId, foto, usuario));
    }

    @GetMapping("/api/fotos/{id}")
    public ResponseEntity<byte[]> ver(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails usuario) {
        ParteFoto foto = fotoService.leer(id, usuario);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(foto.getContentType()))
                // Una foto no cambia nunca: que el navegador la guarde, pero solo para este usuario.
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(foto.getDatos());
    }
}
