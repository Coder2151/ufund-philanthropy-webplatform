package com.ufund.api.ufundapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.ufund.api.ufundapi", "cupboard.controller"})
public class UfundApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(UfundApiApplication.class, args);
    }
}