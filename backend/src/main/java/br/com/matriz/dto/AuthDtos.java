package br.com.matriz.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(@NotBlank(message = "Informe o usuário.") String login,
                               @NotBlank(message = "Informe a senha.") String senha) {
    }

    public record LoginResponse(String token, Instant expiraEm, UsuarioResponse usuario) {
    }
}
