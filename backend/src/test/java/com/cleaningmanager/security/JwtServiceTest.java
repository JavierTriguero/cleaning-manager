package com.cleaningmanager.security;

import com.cleaningmanager.config.JwtProperties;
import com.cleaningmanager.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtService")
class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("clave-de-prueba-de-32-bytes-min!!".getBytes());

    private final JwtService jwtService =
            new JwtService(new JwtProperties(SECRET, Duration.ofHours(1), "test-issuer"));

    private final AppUserDetails user =
            new AppUserDetails(42L, "ada", "", "Ada", Set.of(Role.OPERARIO), true);

    @Test
    @DisplayName("devuelve el mismo principal que firmo")
    void roundTrip() {
        String token = jwtService.generateToken(user);

        assertThat(jwtService.parseToken(token))
                .get()
                .satisfies(parsed -> {
                    assertThat(parsed.id()).isEqualTo(42L);
                    assertThat(parsed.username()).isEqualTo("ada");
                    assertThat(parsed.displayName()).isEqualTo("Ada");
                    assertThat(parsed.roles()).containsExactly(Role.OPERARIO);
                });
    }

    @Test
    @DisplayName("rechaza un token firmado con otra clave")
    void rejectsForeignSignature() {
        String otherSecret = Base64.getEncoder()
                .encodeToString("otra-clave-distinta-de-32-bytes!!".getBytes());
        JwtService otherService =
                new JwtService(new JwtProperties(otherSecret, Duration.ofHours(1), "test-issuer"));

        String token = otherService.generateToken(user);

        assertThat(jwtService.parseToken(token)).isEmpty();
    }

    @Test
    @DisplayName("rechaza un token ya caducado")
    void rejectsExpiredToken() throws InterruptedException {
        JwtService shortLived =
                new JwtService(new JwtProperties(SECRET, Duration.ofMillis(1), "test-issuer"));

        String token = shortLived.generateToken(user);
        Thread.sleep(1200); // el claim exp tiene precision de segundos, hay que cruzar uno entero

        assertThat(shortLived.parseToken(token)).isEmpty();
    }

    @Test
    @DisplayName("no arranca con una clave demasiado corta")
    void rejectsWeakSecret() {
        String weak = Base64.getEncoder().encodeToString("corta".getBytes());

        assertThatThrownBy(() -> new JwtService(new JwtProperties(weak, Duration.ofHours(1), "test")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("256 bits");
    }
}
