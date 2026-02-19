package ru.nelology.diplom.cloud_filestorage;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.nelology.diplom.cloud_filestorage.dto.JwtResponse;
import ru.nelology.diplom.cloud_filestorage.dto.LoginRequest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class LoginIntegrationTest {
    private static final String POSTGRES_PASSWORD = "gjcnuhz";
    private static final String POSTGRES_USER = "postgres";
    private static final String POSTGRES_DB = "postgres";
    private static final String TEST_LOGIN = "evgeny";
    private static final String TEST_PASSWORD = "123456";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName(POSTGRES_DB)
            .withUsername(POSTGRES_USER)
            .withPassword(POSTGRES_PASSWORD);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.liquibase.enabled", () -> "true");
        registry.add("spring.liquibase.change-log", () -> "classpath:/db/changelog/db.changelog-master.xml"); // Твой путь к миграциям

        registry.add("logging.level.root", () -> "DEBUG");
    }
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String loginUrl;

    @BeforeAll
    static void setUp() {
        postgres.start();

        while (!postgres.isRunning()) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {

            }
        }
    }

    @AfterAll
    static void tearDown() {
        postgres.stop();
    }

    @Test
    void successLogin() {

        this.loginUrl = "http://localhost:" + port + "/cloud/login";
        LoginRequest request = new LoginRequest();
        request.setLogin(TEST_LOGIN);
        request.setPassword(TEST_PASSWORD);

        ResponseEntity<String> response = restTemplate.postForEntity(loginUrl, request, String.class);

        assertTrue(response.getStatusCode().is2xxSuccessful(), "Ожидаем 2xx статус: " + response.getStatusCode());
        String jwt = response.getBody();
        assertNotNull(jwt, "Ответ не должен быть null");
        String[] tokenParts = jwt.split("\\.");
        assertTrue(tokenParts.length >= 3, "JWT должен иметь 3 части");

        String tokenFirstPart = tokenParts[0].substring(16); // Header в Base64


        Assertions.assertEquals("eyJhbGciOiJIUzUxMiJ9", tokenFirstPart, "Первая часть JWT не совпадает");
    }

    @Test
    void unSuccessLogin() {
        // arrange
        this.loginUrl = "http://localhost:" + port + "/cloud/login";
        LoginRequest request = new LoginRequest();
        request.setLogin("  ");
        request.setPassword(TEST_PASSWORD);

        ResponseEntity<String> response = restTemplate.postForEntity(loginUrl, request, String.class);

        assertTrue(response.getStatusCode().is4xxClientError(), "Ожидаем 403 статус: " + response.getStatusCode());
    }
}
