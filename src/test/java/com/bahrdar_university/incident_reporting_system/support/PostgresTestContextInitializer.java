package com.bahrdar_university.incident_reporting_system.support;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Provides an isolated PostgreSQL database for all @SpringBootTest runs:
 * uses Testcontainers PostgreSQL whenever Docker is available (e.g., CI/CD),
 * and falls back to an isolated local database (incident_reporting_test_db) when Docker is absent.
 */
public class PostgresTestContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger log = LoggerFactory.getLogger(PostgresTestContextInitializer.class);
    private static final String TEST_DB_NAME = "incident_reporting_test_db";
    private static volatile PostgreSQLContainer<?> container;
    private static volatile boolean localTestDbPrepared = false;

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        Environment env = ctx.getEnvironment();
        if (isDockerAvailable()) {
            PostgreSQLContainer<?> pg = getOrStartContainer();
            TestPropertyValues.of(
                    "spring.datasource.url=" + pg.getJdbcUrl(),
                    "spring.datasource.username=" + pg.getUsername(),
                    "spring.datasource.password=" + pg.getPassword()
            ).applyTo(ctx.getEnvironment());
            return;
        }

        String adminUrl = env.getProperty("DB_URL", "jdbc:postgresql://localhost:5432/postgres");
        String baseAdminUrl = adminUrl.replaceFirst("/[^/?]+(\\?.*)?$", "/postgres$1");
        String user = env.getProperty("spring.datasource.username", env.getProperty("DB_USERNAME", "postgres"));
        String pass = env.getProperty("spring.datasource.password", env.getProperty("DB_PASSWORD", "kassa"));
        ensureLocalTestDatabase(baseAdminUrl, user, pass);

        String testUrl = baseAdminUrl.replaceFirst("/postgres(\\?.*)?$", "/" + TEST_DB_NAME + "$1");
        TestPropertyValues.of(
                "spring.datasource.url=" + testUrl,
                "spring.datasource.username=" + user,
                "spring.datasource.password=" + pass
        ).applyTo(ctx.getEnvironment());
    }

    private static boolean isDockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable ex) {
            return false;
        }
    }

    private static synchronized PostgreSQLContainer<?> getOrStartContainer() {
        if (container == null) {
            PostgreSQLContainer<?> pg = new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName(TEST_DB_NAME)
                    .withUsername("test")
                    .withPassword("test");
            pg.start();
            container = pg;
            log.info("Started Testcontainers PostgreSQL at {}", pg.getJdbcUrl());
        }
        return container;
    }

    private static synchronized void ensureLocalTestDatabase(String adminUrl, String user, String pass) {
        if (localTestDbPrepared) {
            return;
        }
        try (Connection conn = DriverManager.getConnection(adminUrl, user, pass);
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM pg_database WHERE datname = ?")) {
            ps.setString(1, TEST_DB_NAME);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.execute("CREATE DATABASE " + TEST_DB_NAME);
                        log.info("Created isolated local test database {}", TEST_DB_NAME);
                    }
                }
            }
            localTestDbPrepared = true;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to prepare isolated test database " + TEST_DB_NAME, ex);
        }
    }
}
