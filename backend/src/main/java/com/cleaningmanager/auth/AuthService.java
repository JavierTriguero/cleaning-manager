package com.cleaningmanager.auth;

import com.cleaningmanager.auth.dto.AuthResponse;
import com.cleaningmanager.auth.dto.ChangePasswordRequest;
import com.cleaningmanager.auth.dto.LoginRequest;
import com.cleaningmanager.auth.dto.UserResponse;
import com.cleaningmanager.common.ResourceNotFoundException;
import com.cleaningmanager.security.AppUserDetails;
import com.cleaningmanager.security.JwtService;
import com.cleaningmanager.user.User;
import com.cleaningmanager.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import com.cleaningmanager.common.BusinessRuleException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        // Lanza BadCredentialsException (o DisabledException para cuentas desactivadas), que
        // GlobalExceptionHandler traduce a 401 con un mensaje generico.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));

        AppUserDetails principal = (AppUserDetails) authentication.getPrincipal();
        return AuthResponse.bearer(
                jwtService.generateToken(principal),
                jwtService.expiresInSeconds(),
                UserResponse.from(principal));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("el usuario", userId));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("La contrasena actual no es correcta");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }
}
