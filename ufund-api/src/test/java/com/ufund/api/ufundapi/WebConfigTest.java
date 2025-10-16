package com.ufund.api.ufundapi;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

/**
 * Unit tests for the {@link WebConfig} configuration class.
 * 
 * This test suite verifies that CORS (Cross-Origin Resource Sharing)
 * settings are correctly applied across the application. The WebConfig
 * class enables cross-origin requests for specific HTTP methods.
 * 
 * Each test uses Mockito mocks to isolate the behavior of Spring's
 * {@link CorsRegistry} and {@link CorsRegistration} components without
 * requiring an active Spring Boot context.
 * 
 * @author Alan Wheeler
 * @version 1.0
 */
@Tag("Controller-tier")
public class WebConfigTest {

    /**
     * Confirms that {@code addCorsMappings} registers the global path
     * pattern and enables the expected HTTP methods.
     */
    @Test
    public void addCorsMappings_setsGlobalPathAndMethods() {
        WebConfig config = new WebConfig();
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        when(registry.addMapping(anyString())).thenReturn(registration);
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);

        config.addCorsMappings(registry);

        verify(registry, times(1)).addMapping("/**");
        verify(registration, times(1))
            .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }

    /**
     * Ensures that repeated calls to {@code addCorsMappings} are safe
     * and idempotent, reapplying the same configuration without error.
     */
    @Test
    public void addCorsMappings_isSafeIfCalledTwice() {
        WebConfig config = new WebConfig();
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        when(registry.addMapping(anyString())).thenReturn(registration);
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);

        config.addCorsMappings(registry);
        config.addCorsMappings(registry);

        verify(registry, times(2)).addMapping("/**");
        verify(registration, times(2))
            .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }
}
