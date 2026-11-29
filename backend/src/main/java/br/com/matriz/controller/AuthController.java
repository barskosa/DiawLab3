package br.com.matriz.controller;

import br.com.matriz.dto.AuthDtos.LoginRequest;
import br.com.matriz.dto.AuthDtos.LoginResponse;
import br.com.matriz.dto.UsuarioResponse;
import br.com.matriz.security.UsuarioLogado;
import br.com.matriz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }

    @GetMapping("/me")
    public UsuarioResponse me(@UsuarioLogado String usuarioId) {
        return auth.me(usuarioId);
    }
}
