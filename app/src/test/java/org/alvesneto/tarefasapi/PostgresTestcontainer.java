package org.alvesneto.tarefasapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestcontainer {

    @Bean
    @ServiceConnection
        // o Spring usa a URL, o usuário e a senha deste container
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:16-alpine");   // a mesma imagem do cluster
    }
}
