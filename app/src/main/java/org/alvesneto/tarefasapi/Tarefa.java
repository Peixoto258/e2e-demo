package org.alvesneto.tarefasapi;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Tarefa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String titulo;

    @Column
    private boolean concluida;

    public Tarefa(@NotBlank String titulo) {
        this.titulo = titulo;
    }

    public Tarefa() {
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setConcluida(Boolean concluida) {
        this.concluida = concluida;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Boolean getConcluida() {
        return concluida;
    }

    public void concluir() {
        if (concluida) throw new IllegalStateException("Tarefa já está concluída");
        this.concluida = true;
    }
}
