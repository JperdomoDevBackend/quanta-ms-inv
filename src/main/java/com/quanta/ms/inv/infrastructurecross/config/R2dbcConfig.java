package com.quanta.ms.inv.infrastructurecross.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

/**
 * Enables reactive R2DBC repositories.
 * ConnectionFactory is auto-configured by Spring Boot from spring.r2dbc.* properties.
 */
@Configuration
@EnableR2dbcRepositories(basePackages = "com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces")
public class R2dbcConfig {
}
