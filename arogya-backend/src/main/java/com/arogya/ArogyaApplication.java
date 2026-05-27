package com.arogya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AROGYA - Mental Health Support System
 * Main Spring Boot application entry point.
 *
 * Features:
 * - JWT Authentication & Role-based Authorization
 * - Mood Tracking with Analytics
 * - Mental Health Assessments
 * - Appointment Booking with Counselors
 * - Anonymous Community Forum
 * - Wellness Content (Meditation, Breathing, Motivation, Sleep)
 * - Admin Dashboard
 * - Email Notifications
 *
 * Swagger UI: http://localhost:8080/swagger-ui/index.html
 */
@SpringBootApplication
public class ArogyaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArogyaApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  AROGYA Mental Health System Started!");
        System.out.println("  Swagger: http://localhost:8080/swagger-ui/index.html");
        System.out.println("========================================\n");
    }
}
