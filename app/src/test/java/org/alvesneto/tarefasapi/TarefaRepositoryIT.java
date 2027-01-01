package org.alvesneto.tarefasapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(PostgresTestcontainer.class)
class TarefaRepositoryIT {

    @Autowired
    TarefaRepository repository;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void flywayAplicouTodasAsMigracoes() {
        var versoes = jdbc.queryForList(
                "select version from flyway_schema_history where success order by installed_rank",
                String.class);
        assertThat(versoes).containsExactly("1", "2", "3");
    }

    @Test
    void salvaEBuscaComDataDeCriacao() {
        Tarefa salva = repository.save(new Tarefa("integração"));

        Tarefa lida = repository.findById(salva.getId()).orElseThrow();

        assertThat(lida.getTitulo()).isEqualTo("integração");
        assertThat(lida.getCriadaEm()).isNotNull();
    }
}