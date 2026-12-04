package com.cleaningmanager.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea el primer administrador al arrancar, solo si la tabla de usuarios esta vacia.
 *
 * <p>Como no hay registro publico, sin esto nadie podria entrar la primera vez. Despues de
 * ese primer arranque no hace nada, aunque la variable de entorno siga definida.</p>
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminBootstrap(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.admin.username:admin}") String username,
                          @Value("${app.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        if (password == null || password.isBlank()) {
            log.warn("No hay usuarios y APP_ADMIN_PASSWORD esta vacia: nadie podra entrar. "
                    + "Define APP_ADMIN_PASSWORD (por ejemplo en el .env) y reinicia.");
            return;
        }
        userRepository.save(new User(username.trim(), passwordEncoder.encode(password), "Administrador", Role.ADMIN));
        log.info("Creado el administrador inicial '{}'. Cambia su contrasena cuanto antes.", username);
    }
}
