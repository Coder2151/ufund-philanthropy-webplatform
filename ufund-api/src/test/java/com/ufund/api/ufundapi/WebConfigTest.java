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
 * Tests for the WebConfig class.
 * 
 * These tests make sure that CORS is set up correctly.
 */
@Tag("Controller-tier")
public class WebConfigTest {

    /**
     * Checks that the global path and allowed HTTP methods are set correctly.
     */
    @Test
    public void addCorsMappings_setsGlobalPathAndMethods() {
        // create mock versions of the Spring objects
        WebConfig config = new WebConfig();
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        // make addMapping return the mock registration
        when(registry.addMapping(anyString())).thenReturn(registration);
        // make allowedMethods return the same registration to allow chaining
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);

        // run the method being tested
        config.addCorsMappings(registry);

        // verify that the path and methods were configured
        verify(registry, times(1)).addMapping("/**");
        verify(registration, times(1))
            .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }

    /**
     * Makes sure the method can be called twice without issues.
     */
    @Test
    public void addCorsMappings_isSafeIfCalledTwice() {
        WebConfig config = new WebConfig();
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        when(registry.addMapping(anyString())).thenReturn(registration);
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);

        // call twice
        config.addCorsMappings(registry);
        config.addCorsMappings(registry);

        // verify both calls did the same work
        verify(registry, times(2)).addMapping("/**");
        verify(registration, times(2))
            .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }
}
