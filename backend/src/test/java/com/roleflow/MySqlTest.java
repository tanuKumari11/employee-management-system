package com.roleflow;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** The tests of ApiTest again, on a real MySQL. Skipped on a computer without Docker. */
@SpringBootTest(properties = "app.demo-enabled=true")
@Testcontainers(disabledWithoutDocker = true)
class MySqlTest extends ApiTest {

    @Container
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4");
}
