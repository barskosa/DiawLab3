package br.com.matriz.controller;

import br.com.matriz.dto.CurriculoDtos.OfertaResponse;
import br.com.matriz.dto.MatriculaDtos.AlunoDaTurma;
import br.com.matriz.security.UsuarioLogado;
import br.com.matriz.service.TurmaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Área do professor (ROLE_PROFESSOR). */
@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final TurmaService turmas;

    public ProfessorController(TurmaService turmas) {
        this.turmas = turmas;
    }

    @GetMapping("/ofertas")
    public List<OfertaResponse> ofertas(@UsuarioLogado String professorId) {
        return turmas.minhasOfertas(professorId);
    }

    @GetMapping("/ofertas/{ofertaId}/alunos")
    public List<AlunoDaTurma> alunos(@UsuarioLogado String professorId, @PathVariable String ofertaId) {
        return turmas.alunos(professorId, ofertaId);
    }
}
