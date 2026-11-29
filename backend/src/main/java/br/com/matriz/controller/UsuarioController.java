package br.com.matriz.controller;

import br.com.matriz.dto.UsuarioRequest;
import br.com.matriz.dto.UsuarioResponse;
import br.com.matriz.model.Perfil;
import br.com.matriz.security.UsuarioLogado;
import br.com.matriz.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Alunos, professores e secretaria — acesso exclusivo da secretaria. */
@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('SECRETARIA')")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Perfil perfil) {
        return service.listar(perfil);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable String id, @Valid @RequestBody UsuarioRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id, @UsuarioLogado String solicitanteId) {
        service.remover(id, solicitanteId);
    }
}
