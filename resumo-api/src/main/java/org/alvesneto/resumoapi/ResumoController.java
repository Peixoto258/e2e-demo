package org.alvesneto.resumoapi;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ResumoController {

    private final TarefasClient tarefas;

    public ResumoController(TarefasClient tarefas) {
        this.tarefas = tarefas;
    }

    @GetMapping("/resumo")
    public Resumo resumo() {
        var lista = tarefas.listar();
        long concluidas = lista.stream().filter(TarefaResumo::concluida).count();
        return new Resumo(lista.size(), concluidas, lista.size() - concluidas);
    }

    @ExceptionHandler(TarefasIndisponivelException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> indisponivel(TarefasIndisponivelException e) {
        return Map.of("erro", e.getMessage());
    }
}