//package com.mtgr.pollreactivebackend.persistence;
//
//import com.mtgr.pollreactivebackend.PollReactiveBackendApplication;
//import com.mtgr.pollreactivebackend.domain.models.user.Vote;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserAlias;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserId;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserName;
//import com.mtgr.pollreactivebackend.domain.models.user.valueobjects.UserPassword;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.containers.wait.strategy.Wait;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import org.testcontainers.utility.DockerImageName;
//import reactor.test.StepVerifier;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@Testcontainers
//@SpringBootTest(classes = PollReactiveBackendApplication.class)
//class VoteRepositoryAdapterTest {
//
//    private static final int POSTGRES_PORT = 5432;
//
//    @Container
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
//            DockerImageName.parse("postgres:15-alpine"))
//            .withDatabaseName("my-db")
//            .withUsername("postgres")
//            .withPassword("changeme")
//            .waitingFor(Wait.forListeningPort());
//
//    @DynamicPropertySource
//    static void overrideProperties(DynamicPropertyRegistry registry) {
//        String host = postgres.getHost();
//        Integer mappedPort = postgres.getMappedPort(POSTGRES_PORT);
//        String database = postgres.getDatabaseName();
//
//        // R2DBC — include the schema in the connection URL
//        String r2dbcUrl = String.format(
//                "r2dbc:postgresql://%s:%d/%s?currentSchema=poll_reactive_backend",
//                host, mappedPort, database
//        );
//        registry.add("spring.r2dbc.url", () -> r2dbcUrl);
//        registry.add("spring.r2dbc.username", postgres::getUsername);
//        registry.add("spring.r2dbc.password", postgres::getPassword);
//
//        // Connection pool
//        registry.add("spring.r2dbc.pool.initial-size", () -> "1");
//        registry.add("spring.r2dbc.pool.max-size", () -> "5");
//
//        // Flyway — point it at the same schema
//        String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s", host, mappedPort, database);
//        registry.add("spring.flyway.url", () -> jdbcUrl);
//        registry.add("spring.flyway.user", postgres::getUsername);
//        registry.add("spring.flyway.password", postgres::getPassword);
//        registry.add("spring.flyway.driver-class-name", () -> "org.postgresql.Driver");
//        registry.add("spring.flyway.schemas", () -> "poll_reactive_backend");       // ← add
//        registry.add("spring.flyway.default-schema", () -> "poll_reactive_backend"); // ← add
//    }
//
//    @Autowired
//    UserRepositoryAdapter underTest;
//
//    @Test
//    void itShouldSaveAnUserProfile() {
//        Vote profileToSave = Vote.builder()
//                .userId(UserId.random())
//                .userName(UserName.of("John Doe"))
//                .userAlias(UserAlias.of("Alias"))
//                .userPassword(UserPassword.of("Password"))
//                .build();
//
//        StepVerifier.create(underTest.save(profileToSave))
//                .assertNext(savedProfile -> {
//                    assertThat(savedProfile.getUserId())
//                            .isEqualTo(profileToSave.getUserId());
//                    assertThat(savedProfile.getUserName())
//                            .isEqualTo(profileToSave.getUserName());
//                    assertThat(savedProfile.getUserAlias())
//                            .isEqualTo(profileToSave.getUserAlias());
//                    assertThat(savedProfile.getUserPassword())
//                            .isEqualTo(profileToSave.getUserPassword());
//                })
//                .verifyComplete();
//    }
//}