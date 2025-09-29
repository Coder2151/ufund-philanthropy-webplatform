package com.ufund.api.ufundapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main entry point for the UFund API application.
 * 
 * This class bootstraps and launches the Spring Boot application that provides
 * RESTful API endpoints for managing community needs and cupboard inventory.
 * 
 * The application uses component scanning to detect Spring components in both
 * the main application package and the cupboard package hierarchy.
 * 
 * @author RG Stracks
 * @version 1.0
 */

@SpringBootApplication
@ComponentScan(basePackages = {"com.ufund.api.ufundapi", "cupboard"})
public class UfundApiApplication {

/**
     * Main method that serves as the entry point for the Spring Boot application.
     * 
     * This method delegates to Spring Boot's {@link SpringApplication} to
     * initialize the application context, start the embedded web server,
     * and launch the UFund API service on the configured port (default: 8080).
     * 
     * Once started, the application will be available to handle HTTP requests
     * for managing cupboard needs including creation, retrieval, updating,
     * searching, and deletion operations.
     * 
     * @param args command line arguments passed to the application
     *             (can be used to override Spring configuration)
     * 
     * @see SpringApplication#run(Class, String...)
     */

    public static void main(String[] args) {
        SpringApplication.run(UfundApiApplication.class, args);
    }
}