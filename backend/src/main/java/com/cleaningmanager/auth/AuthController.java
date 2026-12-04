package com.cleaningmanager.auth;

import com.cleaningmanager.auth.dto.AuthResponse;
import com.cleaningmanager.auth.dto.ChangePasswordRequest;
import com.cleaningmanager.auth.dto.LoginRequest;
import com.cleaningmanager.auth.dto.UserResponse;
import com.cleaningmanager.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Login y datos del usuario actual. Las cuentas las crea un administrador desde Empleados. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Login, usuario actual y cambio de contrasena")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Intercambia credenciales por un token de acceso")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Devuelve el usuario asociado al token actual")
    public UserResponse me(@AuthenticationPrincipal AppUserDetails principal) {
        return UserResponse.from(principal);
    }

    @PostMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Cambia la contrasena del usuario actual")
    public void changePassword(@AuthenticationPrincipal AppUserDetails principal,
                               @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(principal.id(), request);
    }
}
