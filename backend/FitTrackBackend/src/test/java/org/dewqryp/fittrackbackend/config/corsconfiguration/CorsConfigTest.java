package org.dewqryp.fittrackbackend.config.corsconfiguration;



import org.dewqryp.fittrackbackend.config.CorsConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

public class CorsConfigTest {

    private CorsConfigurationSource corsConfigurationSource;

    @BeforeEach
    void setUp() {
        CorsConfig corsConfig = new CorsConfig();
        corsConfigurationSource = corsConfig.corsConfigurationSource();
    }

    @Test
    void shouldAllowReactFrontendOrigin() {
        CorsConfiguration configuration = getConfiguration();

        assertThat(configuration.getAllowedOrigins())
                .contains("http://localhost:5173");
    }

    @Test
    void shouldNotAllowOtherOrigins() {
        CorsConfiguration configuration = getConfiguration();

        assertThat(configuration.getAllowedOrigins())
                .doesNotContain("http://localhost:3000");
    }

    @Test
    void shouldAllowRequiredHttpMethods() {
        CorsConfiguration configuration = getConfiguration();

        assertThat(configuration.getAllowedMethods())
                .containsExactlyInAnyOrder(
                        "GET", "POST", "PUT",
                        "PATCH", "DELETE", "OPTIONS"
                );
    }

    @Test
    void shouldAllowRequiredHeaders() {
        CorsConfiguration configuration = getConfiguration();

        assertThat(configuration.getAllowedHeaders())
                .containsExactlyInAnyOrder(
                        "Authorization", "Content-Type"
                );
    }

    @Test
    void shouldNotAllowCredentials() {
        CorsConfiguration configuration = getConfiguration();

        assertThat(configuration.getAllowCredentials()).isFalse();
    }

    private CorsConfiguration getConfiguration() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/workout-sessions");

        return corsConfigurationSource.getCorsConfiguration(request);
    }
}
