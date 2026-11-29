package br.com.matriz.controller;

import br.com.matriz.dto.CurriculoDtos.*;
import br.com.matriz.service.CurriculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Currículos semestrais e suas ofertas. Leitura para qualquer usuário logado; alterações pela secretaria. */
@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService service;

    public CurriculoController(CurriculoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CurriculoResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse criar(@Valid @RequestBody CurriculoRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}/periodo")
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse alterarPeriodo(@PathVariable String id, @Valid @RequestBody PeriodoRequest request) {
        return service.alterarPeriodo(id, request);
    }

    @PostMapping("/{id}/abrir")
    @PreAuthorize("hasRole('SECRETARIA')")
    public CurriculoResponse abrir(@PathVariable String id) {
        return service.abrirMatriculas(id);
    }

    @PostMapping("/{id}/encerrar")
    @PreAuthorize("hasRole('SECRETARIA')")
    public EncerramentoResponse encerrar(@PathVariable String id) {
        return service.encerrarMatriculas(id);
    }

    @GetMapping("/{id}/ofertas")
    public List<OfertaResponse> ofertas(@PathVariable String id) {
        return service.ofertas(id);
    }

    @PostMapping("/{id}/ofertas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public OfertaResponse adicionarOferta(@PathVariable String id, @Valid @RequestBody OfertaRequest request) {
        return service.adicionarOferta(id, request);
    }

    @PutMapping("/{id}/ofertas/{ofertaId}/professor")
    @PreAuthorize("hasRole('SECRETARIA')")
    public OfertaResponse alterarProfessor(@PathVariable String id, @PathVariable String ofertaId,
                                           @Valid @RequestBody ProfessorRequest request) {
        return service.alterarProfessor(id, ofertaId, request);
    }

    @DeleteMapping("/{id}/ofertas/{ofertaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void removerOferta(@PathVariable String id, @PathVariable String ofertaId) {
        service.removerOferta(id, ofertaId);
    }
}
