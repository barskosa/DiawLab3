package br.com.matriz.service;

import br.com.matriz.dto.MatriculaDtos.*;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.*;
import br.com.matriz.repository.MatriculaRepository;
import br.com.matriz.repository.OfertaRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Casos de uso do aluno: matricular-se, cancelar e acompanhar a própria grade. */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final OfertaRepository ofertas;
    private final UsuarioService usuarios;
    private final CurriculoService curriculos;
    private final CobrancaService cobrancas;
    private final AtualizadorOferta atualizador;
    private final VisaoOfertas visao;
    private final Clock clock;

    public MatriculaService(MatriculaRepository matriculas, OfertaRepository ofertas, UsuarioService usuarios,
                            CurriculoService curriculos, CobrancaService cobrancas, AtualizadorOferta atualizador,
                            VisaoOfertas visao, Clock clock) {
        this.matriculas = matriculas;
        this.ofertas = ofertas;
        this.usuarios = usuarios;
        this.curriculos = curriculos;
        this.cobrancas = cobrancas;
        this.atualizador = atualizador;
        this.visao = visao;
        this.clock = clock;
    }

    public PainelAlunoResponse painel(String alunoId) {
        usuarios.buscarAluno(alunoId);
        return curriculos.vigente().map(c -> {
            List<Matricula> doSemestre = matriculas.findByAlunoIdOrderByCriadaEmDesc(alunoId).stream()
                    .filter(m -> m.getCurriculoId().equals(c.getId()))
                    .filter(m -> m.getStatus() != StatusMatricula.CANCELADA)
                    .toList();
            List<Matricula> ativas = doSemestre.stream().filter(Matricula::estaAtiva).toList();
            return new PainelAlunoResponse(curriculos.resposta(c), visao.ofertas(ofertas.findByCurriculoId(c.getId())),
                    visao.matriculas(doSemestre), limite(ativas, TipoMatricula.OBRIGATORIA),
                    limite(ativas, TipoMatricula.OPTATIVA), cobrancas.doAluno(alunoId, c.getId()).orElse(null));
        }).orElseGet(() -> new PainelAlunoResponse(null, List.of(), List.of(),
                new Limite(0, Aluno.MAX_OBRIGATORIAS), new Limite(0, Aluno.MAX_OPTATIVAS), null));
    }

    public List<MatriculaResponse> historico(String alunoId) {
        return visao.matriculas(matriculas.findByAlunoIdOrderByCriadaEmDesc(alunoId));
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest r) {
        Aluno aluno = usuarios.buscarAluno(alunoId);
        Oferta oferta = ofertas.findById(r.ofertaId()).orElseThrow(() -> new RecursoNaoEncontradoException("Oferta"));
        Curriculo curriculo = curriculos.buscar(oferta.getCurriculoId());
        curriculo.validarAceitaMatriculas(hoje());
        aluno.validarNovaMatricula(oferta.getId(), r.tipo(),
                matriculas.findByAlunoIdAndCurriculoIdAndStatus(alunoId, curriculo.getId(), StatusMatricula.ATIVA));

        Oferta ocupada = atualizador.alterar(oferta.getId(), Oferta::registrarInscricao);
        Matricula matricula;
        try {
            matricula = matriculas.save(new Matricula(alunoId, ocupada, r.tipo(), clock.instant()));
        } catch (DuplicateKeyException e) {
            atualizador.alterar(oferta.getId(), Oferta::liberarVaga);
            throw new RegraNegocioException("Você já está matriculado(a) nesta disciplina.");
        }
        cobrancas.notificar(alunoId, curriculo, false);
        return visao.matricula(matricula);
    }

    public MatriculaResponse cancelar(String alunoId, String matriculaId) {
        Matricula m = matriculas.findById(matriculaId).filter(x -> x.pertenceA(alunoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula"));
        Curriculo curriculo = curriculos.buscar(m.getCurriculoId());
        curriculo.validarAceitaMatriculas(hoje());
        m.cancelar(clock.instant());
        matriculas.save(m);
        atualizador.alterar(m.getOfertaId(), Oferta::liberarVaga);
        cobrancas.notificar(alunoId, curriculo, false);
        return visao.matricula(m);
    }

    private static Limite limite(List<Matricula> ativas, TipoMatricula tipo) {
        return new Limite((int) ativas.stream().filter(m -> m.getTipo() == tipo).count(), Aluno.limitePara(tipo));
    }

    private LocalDate hoje() {
        return LocalDate.now(clock);
    }
}
