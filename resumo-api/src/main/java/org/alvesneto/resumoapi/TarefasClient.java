package org.alvesneto.resumoapi;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class TarefasClient {

    private final RestClient rest;

    public TarefasClient(RestClient tarefasRestClient) {
        this.rest = tarefasRestClient;
    }

    public List<TarefaResumo> listar() {
        try {
            return rest.get()
                    .uri("/tarefas")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<TarefaResumo>>() {});
        } catch (RestClientException e) {
            throw new TarefasIndisponivelException(e);
        }
    }
}