package br.com.matriz.service;

import br.com.matriz.dto.CurriculoDtos.*;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.*;
import br.com.matriz.repository.CurriculoRepository;
import br.com.matriz.repository.MatriculaRepository;
import br.com.matriz.repository.OfertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Geração do currículo semestral, ofertas e controle do período de matrículas (secretaria). */
@Service
public class CurriculoService {

    private static final Logger log = LoggerFactory.getLogger(CurriculoService.class);

    private final CurriculoRepository curriculos;
    private final OfertaRepository ofertas;
    private final MatriculaRepository matriculas;
    private final DisciplinaService disciplinas;
    private final UsuarioService usuarios;
    private final CobrancaService cobrancas;
    private final AtualizadorOferta atualizador;
    private final VisaoOfertas visao;
    private final Clock clock;

    public CurriculoService(CurriculoRepository curriculos, OfertaRepository ofertas, MatriculaRepository matriculas,
                            DisciplinaService disciplinas, UsuarioService usuarios, CobrancaService cobrancas,
                            AtualizadorOferta atualizador, VisaoOfertas visao, Clock clock) {
        this.curriculos = curriculos;
        this.ofertas = ofertas;
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
        this.cobrancas = cobrancas;
        this.atualizador = atualizador;
        this.visao = visao;
        this.clock = clock;
    }

    public List<CurriculoResponse> listar() {
        return curriculos.findAllByOrderBySemestreDesc().stream().map(this::resposta).toList();
    }

    public CurriculoResponse criar(CurriculoRequest r) {
        if (curriculos.existsBySemestre(r.semestre())) {
            throw new RegraNegocioException("Já existe um currículo para o semestre " + r.semestre() + ".");
        }
        return resposta(curriculos.save(new Curriculo(r.semestre(), new PeriodoMatricula(r.inicio(), r.fim()))));
    }

    public CurriculoResponse alterarPeriodo(String id, PeriodoRequest r) {
        Curriculo c = buscar(id);
        if (!c.podeSerAlterado()) {
            throw new RegraNegocioException("O período deste semestre já foi encerrado.");
        }
        c.setPeriodo(new PeriodoMatricula(r.inicio(), r.fim()));
        return resposta(curriculos.save(c));
    }

    public CurriculoResponse abrirMatriculas(String id) {
        Curriculo c = buscar(id);
        if (curriculos.findByStatus(StatusCurriculo.MATRICULAS_ABERTAS).stream().anyMatch(o -> !o.getId().equals(id))) {
            throw new RegraNegocioException("Já existe outro semestre com matrículas abertas. Encerre-o primeiro.");
        }
        if (ofertas.findByCurriculoId(id).isEmpty()) {
            throw new RegraNegocioException("Oferte ao menos uma disciplina antes de abrir as matrículas.");
        }
        c.abrirMatriculas();
        return resposta(curriculos.save(c));
    }

    /**
     * Encerra o período: ofertas com pelo menos 3 alunos ficam ativas e as demais são
     * canceladas (junto com suas matrículas). Em seguida, cada aluno do semestre tem a
     * cobrança emitida no sistema de cobranças.
     */
    public EncerramentoResponse encerrarMatriculas(String id) {
        Curriculo c = buscar(id);
        Instant agora = clock.instant();
        c.encerrarMatriculas(agora);
        curriculos.save(c); // a partir daqui nenhuma nova matrícula é aceita

        int ativas = 0, canceladas = 0, matriculasCanceladas = 0;
        for (Oferta oferta : ofertas.findByCurriculoId(id)) {
            Oferta consolidada = atualizador.alterar(oferta.getId(), Oferta::consolidar);
            if (consolidada.getStatus() == StatusOferta.ATIVA) {
                ativas++;
            } else if (consolidada.getStatus() == StatusOferta.CANCELADA) {
                canceladas++;
                for (Matricula m : matriculas.findByOfertaIdAndStatus(consolidada.getId(), StatusMatricula.ATIVA)) {
                    m.marcarDisciplinaCancelada(agora);
                    matriculas.save(m);
                    matriculasCanceladas++;
                }
            }
        }
        Set<String> alunos = new LinkedHashSet<>();
        matriculas.findByCurriculoId(id).forEach(m -> alunos.add(m.getAlunoId()));
        alunos.forEach(alunoId -> cobrancas.notificar(alunoId, c, true));

        log.info("Semestre {} encerrado: {} ofertas ativas, {} canceladas, {} alunos notificados",
                c.getSemestre(), ativas, canceladas, alunos.size());
        return new EncerramentoResponse(resposta(c), ativas, canceladas, matriculasCanceladas, alunos.size());
    }

    /** Encerra automaticamente os semestres cujo período de matrículas já terminou. */
    public int encerrarVencidos() {
        LocalDate hoje = LocalDate.now(clock);
        List<Curriculo> vencidos = curriculos.findByStatus(StatusCurriculo.MATRICULAS_ABERTAS).stream()
                .filter(c -> c.getPeriodo().terminouAntesDe(hoje))
                .toList();
        vencidos.forEach(c -> encerrarMatriculas(c.getId()));
        return vencidos.size();
    }

    public List<OfertaResponse> ofertas(String curriculoId) {
        buscar(curriculoId);
        return visao.ofertas(ofertas.findByCurriculoId(curriculoId));
    }

    public OfertaResponse adicionarOferta(String curriculoId, OfertaRequest r) {
        Curriculo c = buscar(curriculoId);
        if (!c.podeSerAlterado()) {
            throw new RegraNegocioException("Não é possível ofertar disciplinas em um semestre encerrado.");
        }
        Disciplina d = disciplinas.buscar(r.disciplinaId());
        Professor p = usuarios.buscarProfessor(r.professorId());
        if (ofertas.existsByCurriculoIdAndDisciplinaId(curriculoId, d.getId())) {
            throw new RegraNegocioException("A disciplina " + d.getCodigo() + " já foi ofertada neste semestre.");
        }
        return visao.oferta(ofertas.save(new Oferta(c.getId(), d.getId(), p.getId())));
    }

    public OfertaResponse alterarProfessor(String curriculoId, String ofertaId, ProfessorRequest r) {
        Curriculo c = buscar(curriculoId);
        if (!c.podeSerAlterado()) {
            throw new RegraNegocioException("O semestre já foi encerrado.");
        }
        Professor p = usuarios.buscarProfessor(r.professorId());
        Oferta o = atualizador.alterar(buscarOferta(curriculoId, ofertaId).getId(), of -> of.setProfessorId(p.getId()));
        return visao.oferta(o);
    }

    public void removerOferta(String curriculoId, String ofertaId) {
        Curriculo c = buscar(curriculoId);
        Oferta o = buscarOferta(curriculoId, ofertaId);
        if (!c.podeSerAlterado() || o.getInscritos() > 0) {
            throw new RegraNegocioException("Só é possível remover ofertas sem alunos inscritos e de semestres não encerrados.");
        }
        ofertas.delete(o);
    }

    public Curriculo buscar(String id) {
        return curriculos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Currículo"));
    }

    /** Semestre com matrículas abertas ou, se não houver, o mais recente já encerrado. */
    public Optional<Curriculo> vigente() {
        return curriculos.findFirstByStatusOrderBySemestreDesc(StatusCurriculo.MATRICULAS_ABERTAS)
                .or(() -> curriculos.findFirstByStatusOrderBySemestreDesc(StatusCurriculo.MATRICULAS_ENCERRADAS));
    }

    public CurriculoResponse resposta(Curriculo c) {
        return CurriculoResponse.de(c, LocalDate.now(clock), ofertas.findByCurriculoId(c.getId()).size());
    }

    private Oferta buscarOferta(String curriculoId, String ofertaId) {
        return ofertas.findById(ofertaId).filter(o -> o.getCurriculoId().equals(curriculoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta"));
    }
}
