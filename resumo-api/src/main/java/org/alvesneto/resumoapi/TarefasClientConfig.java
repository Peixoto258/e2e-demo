package org.alvesneto.resumoapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class TarefasClientConfig {

    @Bean
    RestClient tarefasRestClient(@Value("${tarefas.url}") String url,
                                 @Value("${tarefas.timeout}") Duration timeout) {
        var httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
        var factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(timeout);
        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }
}