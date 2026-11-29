package br.com.matriz.exception;

/** Violação de uma regra do domínio de matrículas (HTTP 422). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String message) {
        super(message);
    }
}
