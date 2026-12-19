package org.alvesneto.tarefasapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TarefaTest {

    @Test
    void naoPodeConcluirDuasVezes() {
        Tarefa t = new Tarefa("Estudar");
        t.concluir();
        assertTrue(t.getConcluida());
        assertThrows(IllegalStateException.class, t::concluir);
    }

    @Test
    void guardaOTitulo() {
        assertEquals("Errado", new Tarefa("Estudar").getTitulo());
    }

}
