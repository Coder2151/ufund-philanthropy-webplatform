package com.ufund.api.ufundapi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration class for web-related settings in the UFund API application.
 * 
 * This class enables and configures Cross-Origin Resource Sharing (CORS)
 * to allow web applications from different domains to access the UFund API.
 * 
 * The configuration permits all HTTP methods commonly used in RESTful APIs,
 * enabling full CRUD operations from cross-origin clients such as frontend
 * applications running in web browsers.
 * 
 * @author RG Stracks
 * @version 1.0
 */

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configures CORS mappings for the application.
     * 
     * This method sets up CORS policies to allow cross-origin requests
     * from any origin to all API endpoints. It specifically enables the
     * following HTTP methods:
     * 
     *   HEAD - For resource metadata checks
     *   GET - For retrieving resources
     *   PUT - For updating existing resources
     *   POST - For creating new resources
     *   DELETE - For removing resources
     *   PATCH - For partial resource updates
     * 
     * 
     * The configuration applies to all endpoints ("/**") and uses default
     * settings for allowed headers, credentials, and pre-flight caching.
     * 
     * @param registry the CORS registry to which mappings and configurations are added
     * 
     * @see CorsRegistry
     */

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }
}