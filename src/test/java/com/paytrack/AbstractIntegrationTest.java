package com.paytrack;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;


/**
 * Base class for all integration tests in the PayTrack application.
 * Spins up an isolated, ephemeral PostgreSQL Docker container using Testcontainers
 * and boots the full Spring Boot application context on a random port.
 *
 * Test Environment & Configuration Parameters:
 * - Web Environment: SpringBootTest.WebEnvironment.RANDOM_PORT (avoids port conflicts during test runs)
 * - Active Spring Profile: "test" (loads test-specific properties, e.g., application-test.yml)
 * - Docker Image: "postgres:15-alpine" (lightweight PostgreSQL instance for realistic database & Flyway testing)
 * - Database Name: "paytrack"
 * - Database Username: "paytrack"
 * - Database Password: "paytrack"
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

	// Base PostgreSQL Testcontainer definition using the lightweight Alpine 15 image
    private static final PostgreSQLContainer<?> POSTGRE_SQL_CONTAINER = new PostgreSQLContainer<>("postgres:15-alpine");

    /**
     * Singleton PostgreSQL container instance shared across all subclasses extending AbstractIntegrationTest.
     * The @ServiceConnection annotation automatically configures Spring Boot's DataSource
     * (JDBC URL, username, password) to connect to this dynamically mapped container.
     */
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            POSTGRE_SQL_CONTAINER
                    .withDatabaseName("paytrack")
                    .withUsername("paytrack")
                    .withPassword("paytrack");

    // Starts the PostgreSQL container once when the class is loaded into memory,
    // ensuring the database is ready before Spring initializes the application context and runs Flyway migrations
    static {
        POSTGRES.start();
    }
}
