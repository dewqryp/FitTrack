package org.dewqryp.fittrackbackend.bodymeasurement.service;

import org.dewqryp.fittrackbackend.bodymeasurement.dto.BodyMeasurementCreateRequest;
import org.dewqryp.fittrackbackend.bodymeasurement.dto.BodyMeasurementResponse;
import org.dewqryp.fittrackbackend.bodymeasurement.entity.BodyMeasurement;
import org.dewqryp.fittrackbackend.bodymeasurement.repository.BodyMeasurementRepository;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
public class BodyMeasurementServiceIT {
    @Autowired
    private BodyMeasurementService bodyMeasurementService;
    @Autowired
    private BodyMeasurementRepository bodyMeasurementRepository;
    @Autowired
    private UserRepository userRepository;

    @Container
    static PostgreSQLContainer container = new  PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("fittrack-test")
            .withUsername("test")
            .withPassword("test");
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.password", container::getPassword);
        registry.add("spring.datasource.username", container::getUsername);
    }

    @Test
    void shouldCreateBodyMeasurement() {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        BodyMeasurementCreateRequest request = new BodyMeasurementCreateRequest(BigDecimal.valueOf(57.5), 12, "First measurement");

        BodyMeasurementResponse response = bodyMeasurementService.createBodyMeasurement(request, user);
        BodyMeasurement savedMeasurement = bodyMeasurementRepository.findById(response.id()).orElseThrow();
        assertAll(
                () -> assertNotNull(response.id()),
                () -> assertEquals(0, request.weight().compareTo(savedMeasurement.getWeight())),
                () -> assertEquals(request.bodyFatPercentage(), savedMeasurement.getBodyFatPercentage()),
                () -> assertEquals(request.notes(), savedMeasurement.getNotes()),
                () -> assertEquals(user.getId(), savedMeasurement.getUser().getId()),
                () -> assertNotNull(savedMeasurement.getMeasuredAt())
        );
    }
    @Test
    void shouldCreateBodyMeasurementWithoutBodyFatPercentage(){
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        BodyMeasurementCreateRequest request = new BodyMeasurementCreateRequest(BigDecimal.valueOf(57.5), null, "First measurement");

        BodyMeasurementResponse response = bodyMeasurementService.createBodyMeasurement(request, user);
        BodyMeasurement savedMeasurement = bodyMeasurementRepository.findById(response.id()).orElseThrow();
        assertAll(
                () -> assertNotNull(response.id()),
                () -> assertEquals(0, request.weight().compareTo(savedMeasurement.getWeight())),
                () -> assertNull(savedMeasurement.getBodyFatPercentage()),
                () -> assertEquals(request.notes(), savedMeasurement.getNotes()),
                () -> assertEquals(user.getId(), savedMeasurement.getUser().getId()),
                () -> assertNotNull(savedMeasurement.getMeasuredAt())
        );
    }

    @Test
    void shouldGetBodyMeasurementsOrderedByMeasuredAt() {
        User user = userRepository.save(new User("User", "User", "user-" + UUID.randomUUID() + "@example.com", "hashed-password"));
        BodyMeasurement firstBodyMeasurement = new BodyMeasurement(user, BigDecimal.valueOf(60), 12, "First measurement");
        firstBodyMeasurement.setMeasuredAt(OffsetDateTime.now().minusDays(4));
        BodyMeasurement secondBodyMeasurement = new BodyMeasurement(user, BigDecimal.valueOf(69), 12, "Second measurement");
        secondBodyMeasurement.setMeasuredAt(OffsetDateTime.now().minusDays(3));
        BodyMeasurement thirdBodyMeasurement = new BodyMeasurement(user, BigDecimal.valueOf(59), 12, "Third measurement");
        thirdBodyMeasurement.setMeasuredAt(OffsetDateTime.now().minusDays(2));
        BodyMeasurement fourthBodyMeasurement = new BodyMeasurement(user, BigDecimal.valueOf(55), 12, "Fourth measurement");
        fourthBodyMeasurement.setMeasuredAt(OffsetDateTime.now().minusDays(1));
        bodyMeasurementRepository.saveAll(List.of(thirdBodyMeasurement, fourthBodyMeasurement, firstBodyMeasurement, secondBodyMeasurement));
        bodyMeasurementRepository.flush();
        List<BodyMeasurementResponse> bodyMeasurements = bodyMeasurementService.getAllBodyMeasurements(user);
        assertAll(
                () -> assertEquals(4, bodyMeasurements.size()),
                () -> assertEquals("Fourth measurement", bodyMeasurements.get(0).notes()),
                () -> assertEquals("Third measurement", bodyMeasurements.get(1).notes()),
                () -> assertEquals("Second measurement", bodyMeasurements.get(2).notes()),
                () -> assertEquals("First measurement", bodyMeasurements.get(3).notes()),
                () -> assertEquals(fourthBodyMeasurement.getId(), bodyMeasurements.get(0).id()),
                () -> assertEquals(thirdBodyMeasurement.getId(), bodyMeasurements.get(1).id()),
                () -> assertEquals(secondBodyMeasurement.getId(), bodyMeasurements.get(2).id()),
                () -> assertEquals(firstBodyMeasurement.getId(), bodyMeasurements.get(3).id())
        );
    }
    @Test
    void shouldGetOnlyCurrentUserBodyMeasurements() {
        User firstUser = userRepository.save(new User("First", "User", "first-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        User secondUser = userRepository.save(new User("Second", "User", "second-" + UUID.randomUUID() + "@example.com", "hashed-password"));

        BodyMeasurement firstMeasurement = new BodyMeasurement(firstUser, BigDecimal.valueOf(57.5), 12, "First user's measurement");

        BodyMeasurement secondMeasurement = new BodyMeasurement(secondUser, BigDecimal.valueOf(80.0), 18, "Second user's measurement");

        BodyMeasurement anotherFirstMeasurement = new BodyMeasurement(firstUser, BigDecimal.valueOf(58.0), 13, "Another measurement");

        bodyMeasurementRepository.saveAll(List.of(firstMeasurement, secondMeasurement, anotherFirstMeasurement));

        bodyMeasurementRepository.flush();

        List<BodyMeasurementResponse> result = bodyMeasurementService.getAllBodyMeasurements(firstUser);

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(result.stream().allMatch(measurement -> bodyMeasurementRepository.findById(measurement.id()).orElseThrow().getUser().getId().equals(firstUser.getId()))),
                () -> assertTrue(result.stream().noneMatch(measurement -> measurement.notes().equals("Second user's measurement")))
        );
    }
}
