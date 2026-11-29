package br.com.matriz.controller;

import br.com.matriz.dto.CatalogoDtos.DisciplinaRequest;
import br.com.matriz.dto.CatalogoDtos.DisciplinaResponse;
import br.com.matriz.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService service;

    public DisciplinaController(DisciplinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DisciplinaResponse> listar(@RequestParam(required = false) String cursoId) {
        return service.listar(cursoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SECRETARIA')")
    public void remover(@PathVariable String id) {
        service.remover(id);
    }
}
