package org.alvesneto.resumoapi;

public class TarefasIndisponivelException extends RuntimeException {
    public TarefasIndisponivelException(Throwable causa) {
        super("tarefas-api indisponível", causa);
    }
}