package com.careerpilot;


import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

// Reusable by any test that needs a real database
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        // Same image as docker compose, declared as a Postgres-compatible one
        DockerImageName image = DockerImageName.parse("pgvector/pgvector:0.8.7-pg17")
            .asCompatibleSubstituteFor("postgres");
        return new PostgreSQLContainer(image);
    }

}
