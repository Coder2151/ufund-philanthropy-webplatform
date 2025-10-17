package com.ufund.api.ufundapi;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/**
 * Integration test for verifying that the UFund API Spring Boot
 * application loads correctly.
 *
 * This test class ensures that the Spring application context
 * starts without errors and that key configuration beans are
 * properly created and available.
 *
 * @author RG Stracks
 * @version 1.0
 */
@SpringBootTest
class UfundApiApplicationTests {

    @Autowired
    private ApplicationContext context;

    /**
     * Verifies that the Spring application context loads successfully.
     * If this test fails, there is likely a configuration issue
     * preventing the application from starting.
     */
    @Test
    void contextLoads() {
        assertNotNull(context, "The application context should load without errors.");
    }

    /**
     * Simple check that verifies the main application bean exists.
     * This helps confirm that the main configuration class is
     * properly registered in the Spring context.
     */
    @Test
    void mainApplicationBeanExists() {
        Object mainAppBean = context.getBean(UfundApiApplication.class);
        assertNotNull(mainAppBean, "The main UFund API application bean should be present.");
    }
}

