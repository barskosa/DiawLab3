package br.com.matriz.service;

import br.com.matriz.dto.AuthDtos.LoginRequest;
import br.com.matriz.dto.AuthDtos.LoginResponse;
import br.com.matriz.dto.UsuarioResponse;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.model.Usuario;
import br.com.matriz.repository.UsuarioRepository;
import br.com.matriz.security.TokenService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Valida usuário e senha de alunos, professores e secretaria. */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByLogin(request.login().trim().toLowerCase())
                .filter(u -> u.autenticar(request.senha(), encoder))
                .orElseThrow(() -> new BadCredentialsException("Usuário ou senha inválidos."));
        var token = tokens.emitir(usuario);
        return new LoginResponse(token.token(), token.expiraEm(), UsuarioResponse.de(usuario));
    }

    public UsuarioResponse me(String usuarioId) {
        return usuarios.findById(usuarioId).map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário"));
    }
}
