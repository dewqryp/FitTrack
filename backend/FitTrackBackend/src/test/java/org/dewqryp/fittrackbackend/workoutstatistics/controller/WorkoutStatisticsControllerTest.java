package org.dewqryp.fittrackbackend.workoutstatistics.controller;

import jakarta.persistence.EntityNotFoundException;
import org.dewqryp.fittrackbackend.auth.jwt.JwtService;
import org.dewqryp.fittrackbackend.statistics.controller.WorkoutStatisticsController;
import org.dewqryp.fittrackbackend.statistics.dto.WorkoutVolumeResponse;
import org.dewqryp.fittrackbackend.statistics.service.WorkoutStatisticsService;
import org.dewqryp.fittrackbackend.user.entity.User;
import org.dewqryp.fittrackbackend.user.repository.UserRepository;
import org.dewqryp.fittrackbackend.workoutsession.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkoutStatisticsController.class)
public class WorkoutStatisticsControllerTest {
    @MockitoBean
    private WorkoutStatisticsService workoutStatisticsService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    private User createUser() {
        User user = new User("User", "User", "user@example.com", "hashed-password");
        user.setId(UUID.randomUUID());
        return user;
    }
    @Test
    void shouldReturnTotalVolume() throws Exception {
        UUID sessionId = UUID.randomUUID();
        User user = createUser();
        WorkoutVolumeResponse response = new WorkoutVolumeResponse(sessionId, BigDecimal.valueOf(2440));
        when(workoutStatisticsService.getWorkoutVolume(eq(sessionId), any(User.class))).thenReturn(response);
        mockMvc.perform(get("/api/v1/statistics/workout-sessions/{sessionId}/volume", sessionId).with(authentication(new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_USER"))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId.toString()))
                .andExpect(jsonPath("$.totalVolume").value(2440));
        verify(workoutStatisticsService, times(1)).getWorkoutVolume(eq(sessionId), any(User.class));
    }

    @Test
    void shouldReturn404WhenWorkoutSessionNotFound() throws Exception {
        User user = createUser();
        UUID sessionId = UUID.randomUUID();
        doThrow(EntityNotFoundException.class).when(workoutStatisticsService).getWorkoutVolume(eq(sessionId), any(User.class));
        mockMvc.perform(get("/api/v1/statistics/workout-sessions/{sessionId}/volume", sessionId).with(authentication(new UsernamePasswordAuthenticationToken(user, null, List.of(new SimpleGrantedAuthority("ROLE_USER"))))))
                .andExpect(status().isNotFound());
        verify(workoutStatisticsService, times(1)).getWorkoutVolume(eq(sessionId), any(User.class));
    }

}
