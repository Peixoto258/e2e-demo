package org.alvesneto.tarefasapi;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    public record NovaTarefa(@NotBlank String titulo) {
    }

    private final TarefaRepository repo;

    public TarefaController(TarefaRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<Tarefa> criar(@Valid @RequestBody NovaTarefa body) {
        Tarefa t = repo.save(new Tarefa(body.titulo()));
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(t.getId()).toUri();
        return ResponseEntity.created(uri).body(t); // 201
    }

    @GetMapping("/{id}")
    public Tarefa buscar(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PatchMapping("/{id}/concluir")
    @Transactional
    public Tarefa concluir(@PathVariable Long id) {
        Tarefa t = buscar(id);
        try {
            t.concluir();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return repo.save(t);
    }

    @GetMapping
    public List<Tarefa> listar() {
        return repo.findAll();
    }
}
