package com.careerhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * CareerHub Application Entry Point
 * 
 * SYSTEM DESIGN NOTE:
 * @SpringBootApplication is a meta-annotation combining:
 *   - @Configuration: This class can define beans
 *   - @EnableAutoConfiguration: Spring auto-configures based on classpath (detects JPA, Security, etc.)
 *   - @ComponentScan: Scans com.careerhub.* for @Controller, @Service, @Repository, @Component
 * 
 * @EnableScheduling: Activates Spring's task scheduling for our scraper cron jobs.
 * Without this, @Scheduled annotations on ScrapeScheduler would be silently ignored.
 */
@SpringBootApplication
@EnableScheduling
public class CareerHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerHubApplication.class, args);
    }
}
