package org.alvesneto.tarefasapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestcontainer.class)
class TarefaApiIT {

    @Value("${local.server.port}")
    int porta;

    RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://localhost:" + porta);
    }

    @Test
    void listaAsTarefasCriadas() {
        criar("listar 1");
        criar("listar 2");

        List<Map<String, Object>> tarefas = client.get()
                .uri("/tarefas")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        assertThat(tarefas)
                .extracting(t -> t.get("titulo"))
                .contains("listar 1", "listar 2");
    }

    private void criar(String titulo) {
        client.post()
                .uri("/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("titulo", titulo))
                .retrieve()
                .toBodilessEntity();
    }
}