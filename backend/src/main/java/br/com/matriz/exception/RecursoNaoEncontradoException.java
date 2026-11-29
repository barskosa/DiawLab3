package br.com.matriz.exception;

/** Recurso inexistente ou não visível para o usuário autenticado (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso) {
        super(recurso + " não encontrado(a).");
    }
}
