package org.alvesneto.resumoapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TarefaResumo(Long id, String titulo, boolean concluida) {
}