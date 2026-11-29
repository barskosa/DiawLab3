package br.com.matriz.controller;

import br.com.matriz.dto.CobrancaDtos.CobrancaResponse;
import br.com.matriz.dto.MatriculaDtos.*;
import br.com.matriz.security.UsuarioLogado;
import br.com.matriz.service.CobrancaService;
import br.com.matriz.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Área do aluno (ROLE_ALUNO, ver SecurityConfig). Sempre opera sobre o aluno do token. */
@RestController
@RequestMapping("/api/aluno")
public class AlunoController {

    private final MatriculaService matriculas;
    private final CobrancaService cobrancas;

    public AlunoController(MatriculaService matriculas, CobrancaService cobrancas) {
        this.matriculas = matriculas;
        this.cobrancas = cobrancas;
    }

    @GetMapping("/painel")
    public PainelAlunoResponse painel(@UsuarioLogado String alunoId) {
        return matriculas.painel(alunoId);
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> historico(@UsuarioLogado String alunoId) {
        return matriculas.historico(alunoId);
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@UsuarioLogado String alunoId, @Valid @RequestBody MatriculaRequest request) {
        return matriculas.matricular(alunoId, request);
    }

    @DeleteMapping("/matriculas/{id}")
    public MatriculaResponse cancelar(@UsuarioLogado String alunoId, @PathVariable String id) {
        return matriculas.cancelar(alunoId, id);
    }

    @GetMapping("/cobrancas")
    public List<CobrancaResponse> cobrancas(@UsuarioLogado String alunoId) {
        return cobrancas.historicoDoAluno(alunoId);
    }
}
