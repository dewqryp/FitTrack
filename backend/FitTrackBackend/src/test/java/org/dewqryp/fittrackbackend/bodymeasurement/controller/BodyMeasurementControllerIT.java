package org.dewqryp.fittrackbackend.bodymeasurement.controller;

import org.dewqryp.fittrackbackend.auth.jwt.JwtService;
import org.dewqryp.fittrackbackend.bodymeasurement.dto.BodyMeasurementCreateRequest;
import org.dewqryp.fittrackbackend.bodymeasurement.entity.BodyMeasurement;
import org.dewqryp.fittrackbackend.bodymeasurement.repository.BodyMeasurementRepository;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
public class BodyMeasurementControllerIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private BodyMeasurementRepository bodyMeasurementRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtService jwtService;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack-test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @Test
    void shouldCreateBodyMeasurement() throws Exception {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        BodyMeasurementCreateRequest createRequest = new BodyMeasurementCreateRequest(BigDecimal.valueOf(57.5), 8, "Notes");
        String token = jwtService.generateJwtToken(user);
        mockMvc.perform(post("/api/v1/body-measurements").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createRequest))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.weight").value(BigDecimal.valueOf(57.5)))
                .andExpect(jsonPath("$.notes").value("Notes"))
                .andExpect(jsonPath("$.bodyFatPercentage").value(8));

        List<BodyMeasurement> bodyMeasurements = bodyMeasurementRepository.findAllByUser_IdOrderByMeasuredAtDesc(user.getId());
        assertEquals(1, bodyMeasurements.size());
    }

    @Test
    void shouldGetAllBodyMeasurements() throws Exception {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));


        BodyMeasurement older = new BodyMeasurement(user, BigDecimal.valueOf(56.0), 12, "Older");
        older.setMeasuredAt(OffsetDateTime.now().minusDays(2));

        BodyMeasurement newer = new BodyMeasurement(user, BigDecimal.valueOf(58.0), 14, "Newer");
        newer.setMeasuredAt(OffsetDateTime.now().minusDays(1));

        bodyMeasurementRepository.saveAll(List.of(older, newer));
        bodyMeasurementRepository.flush();

        String token = jwtService.generateJwtToken(user);

        mockMvc.perform(get("/api/v1/body-measurements")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].notes").value("Newer"))
                .andExpect(jsonPath("$[1].notes").value("Older"))
                .andExpect(jsonPath("$[0].weight").value(58.0))
                .andExpect(jsonPath("$[1].weight").value(56.0));
    }

    @Test
    void shouldReturnOnlyCurrentUserBodyMeasurements() throws Exception {
        User firstUser = userRepository.save(new User("First", "User", "first-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        User secondUser = userRepository.save(new User("Second", "User", "second-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        bodyMeasurementRepository.saveAll(List.of(new BodyMeasurement(firstUser, BigDecimal.valueOf(57.5), 12, "First user"), new BodyMeasurement(firstUser, BigDecimal.valueOf(58.0), 13, "First user second measurement"), new BodyMeasurement(secondUser, BigDecimal.valueOf(80.0), 18, "Second user")));

        bodyMeasurementRepository.flush();

        String token = jwtService.generateJwtToken(firstUser);

        mockMvc.perform(get("/api/v1/body-measurements")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.notes == 'Second user')]").isEmpty());
    }
    @Test
    void shouldReturn400WhenWeightIsInvalid() throws Exception {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        BodyMeasurementCreateRequest request = new BodyMeasurementCreateRequest(BigDecimal.ZERO, 12, "Invalid weight");

        String token = jwtService.generateJwtToken(user);

        mockMvc.perform(post("/api/v1/body-measurements")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(0, bodyMeasurementRepository.findAllByUser_IdOrderByMeasuredAtDesc(user.getId()).size());
    }
    @Test
    void shouldReturn401WhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/body-measurements"))
                .andExpect(status().isUnauthorized());
    }
    @Test
    void shouldReturn401WhenCreatingMeasurementWithoutAuthentication() throws Exception {
        BodyMeasurementCreateRequest request = new BodyMeasurementCreateRequest(BigDecimal.valueOf(57.5), 12, "Notes");

        mockMvc.perform(post("/api/v1/body-measurements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
