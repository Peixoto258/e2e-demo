package org.alvesneto.resumoapi;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ResumoApiIT {

    static WireMockServer tarefasFalsa = new WireMockServer(options().dynamicPort());

    static {
        tarefasFalsa.start();
    }

    @DynamicPropertySource
    static void propriedades(DynamicPropertyRegistry registry) {
        registry.add("tarefas.url", tarefasFalsa::baseUrl);
        registry.add("tarefas.timeout", () -> "500ms");
    }

    @AfterAll
    static void pararFalsa() {
        tarefasFalsa.stop();
    }

    @Value("${local.server.port}")
    int porta;

    RestClient client;

    @BeforeEach
    void setUp() {
        tarefasFalsa.resetAll();
        client = RestClient.create("http://localhost:" + porta);
    }

    @Test
    void calculaOResumo() {
        tarefasFalsa.stubFor(get("/tarefas").willReturn(okJson("""
                [
                  {"id": 1, "titulo": "a", "concluida": true,  "criadaEm": "2027-01-01T10:00:00"},
                  {"id": 2, "titulo": "b", "concluida": false, "criadaEm": "2027-01-01T10:01:00"},
                  {"id": 3, "titulo": "c", "concluida": false, "criadaEm": "2027-01-01T10:02:00"}
                ]
                """)));

        Map<String, Object> resumo = client.get().uri("/resumo")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        assertThat(resumo)
                .containsEntry("total", 3)
                .containsEntry("concluidas", 1)
                .containsEntry("pendentes", 2);
        tarefasFalsa.verify(getRequestedFor(urlEqualTo("/tarefas")));
    }

    @Test
    void listaVaziaDaZero() {
        tarefasFalsa.stubFor(get("/tarefas").willReturn(okJson("[]")));

        Map<String, Object> resumo = client.get().uri("/resumo")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        assertThat(resumo).containsEntry("total", 0);
    }

    @Test
    void erro500ViraServicoIndisponivel() {
        tarefasFalsa.stubFor(get("/tarefas").willReturn(aResponse().withStatus(500)));

        assertThat(statusDoResumo()).isEqualTo(503);
    }

    @Test
    void lentidaoViraServicoIndisponivel() {
        tarefasFalsa.stubFor(get("/tarefas").willReturn(okJson("[]").withFixedDelay(2000)));

        long inicio = System.currentTimeMillis();
        int status = statusDoResumo();
        long duracao = System.currentTimeMillis() - inicio;

        assertThat(status).isEqualTo(503);
        assertThat(duracao).isLessThan(1500);
    }

    private int statusDoResumo() {
        return client.get().uri("/resumo")
                .exchange((request, response) -> response.getStatusCode().value());
    }
}