package br.com.matriz.exception;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/** Converte exceções em respostas JSON padronizadas: {@code {"mensagem": "...", "campos": {...}}}. */
@RestControllerAdvice
public class ApiExceptionHandler {

    public record Erro(String mensagem, Map<String, String> campos) {
        static Erro de(String mensagem) {
            return new Erro(mensagem, Map.of());
        }
    }

    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<Erro> regra(RegraNegocioException e) {
        return ResponseEntity.unprocessableContent().body(Erro.de(e.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<Erro> naoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Erro.de(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Erro> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new Erro("Verifique os campos destacados.", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Erro> corpoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Erro.de("Corpo da requisição inválido."));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<Erro> duplicado(DuplicateKeyException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Erro.de("Já existe um registro com esses dados."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<Erro> concorrencia(OptimisticLockingFailureException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Erro.de("O registro foi alterado por outra pessoa. Tente novamente."));
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<Erro> autenticacao(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Erro.de("Usuário ou senha inválidos."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Erro> acessoNegado(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Erro.de("Seu perfil não tem acesso a este recurso."));
    }
}
