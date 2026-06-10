package com.mtgr.votingreactivebackend.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

    @Bean(initMethod = "migrate")
    public Flyway flyway(
            @Value("${spring.flyway.url}") String url,
            @Value("${spring.flyway.user}") String user,
            @Value("${spring.flyway.password}") String password,
            @Value("${spring.flyway.schemas}") String schemas
    ) {
        return Flyway.configure()
                .dataSource(url, user, password)
                .schemas(schemas)
                .defaultSchema(schemas)
                .locations("classpath:db/migration")
                .load();
    }
}