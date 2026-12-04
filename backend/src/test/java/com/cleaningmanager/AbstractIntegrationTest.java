package com.cleaningmanager;

import com.cleaningmanager.user.Role;
import com.cleaningmanager.user.User;
import com.cleaningmanager.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base de los tests de integracion: levanta el contexto completo contra un PostgreSQL real,
 * con las migraciones de Flyway aplicadas. Requiere Docker en ejecucion.
 *
 * <p>El contenedor sigue el patron "singleton container": se arranca una vez al cargar esta
 * clase y vive hasta que termina la JVM (Ryuk lo elimina). No se usa {@code @Container}
 * porque esa anotacion lo para al acabar cada clase de test, mientras que Spring reutiliza el
 * mismo contexto, con la URL del contenedor ya parado, en la clase siguiente. Antes de cada test se vacian las tablas y se crea un
 * administrador, de modo que cada test empieza de cero.</p>
 */
@SpringBootTest(properties = "app.admin.password=")
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    protected static final String ADMIN_PASSWORD = "admin-de-pruebas";

    // @ServiceConnection sustituye a la configuracion manual de spring.datasource.*:
    // Boot toma la URL y las credenciales del contenedor ya arrancado.
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** Cabecera Authorization del administrador, lista para usar en cada test. */
    protected String admin;

    @BeforeEach
    void resetDatabase() throws Exception {
        jdbcTemplate.execute("""
                truncate table parte_fotos, partes, contrato_lineas, contratos, presupuesto_lineas, presupuestos,
                               llaves, clientes, empleados, user_roles, users restart identity cascade
                """);
        userRepository.save(new User("admin", passwordEncoder.encode(ADMIN_PASSWORD), "Oficina", Role.ADMIN));
        admin = login("admin", ADMIN_PASSWORD);
    }

    protected static LocalDate hoy() {
        return LocalDate.now(ZoneId.of("Europe/Madrid"));
    }

    protected String login(String username, String password) throws Exception {
        JsonNode body = call(post("/api/auth/login"), null, Map.of("username", username, "password", password),
                status().isOk());
        return "Bearer " + body.get("token").asText();
    }

    // --- Atajos sobre MockMvc: envian JSON, comprueban el estado y devuelven el cuerpo ---

    protected JsonNode getJson(String bearer, String path, ResultMatcher expected) throws Exception {
        return call(get(path), bearer, null, expected);
    }

    protected JsonNode postJson(String bearer, String path, Object body, ResultMatcher expected) throws Exception {
        return call(post(path), bearer, body, expected);
    }

    protected JsonNode putJson(String bearer, String path, Object body, ResultMatcher expected) throws Exception {
        return call(put(path), bearer, body, expected);
    }

    protected JsonNode deleteJson(String bearer, String path, ResultMatcher expected) throws Exception {
        return call(delete(path), bearer, null, expected);
    }

    private JsonNode call(MockHttpServletRequestBuilder request, String bearer, Object body, ResultMatcher expected)
            throws Exception {
        if (bearer != null) {
            request.header(HttpHeaders.AUTHORIZATION, bearer);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        String response = mockMvc.perform(request).andExpect(expected).andReturn().getResponse().getContentAsString();
        return response.isEmpty() ? objectMapper.nullNode() : objectMapper.readTree(response);
    }
}
