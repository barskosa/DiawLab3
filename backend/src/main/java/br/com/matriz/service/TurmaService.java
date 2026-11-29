package br.com.matriz.service;

import br.com.matriz.dto.CurriculoDtos.OfertaResponse;
import br.com.matriz.dto.MatriculaDtos.AlunoDaTurma;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.model.*;
import br.com.matriz.repository.CursoRepository;
import br.com.matriz.repository.MatriculaRepository;
import br.com.matriz.repository.OfertaRepository;
import br.com.matriz.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Casos de uso do professor: consultar os alunos matriculados em cada disciplina que leciona. */
@Service
public class TurmaService {

    private final OfertaRepository ofertas;
    private final MatriculaRepository matriculas;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursos;
    private final UsuarioService usuarios;
    private final VisaoOfertas visao;

    public TurmaService(OfertaRepository ofertas, MatriculaRepository matriculas, UsuarioRepository usuarioRepository,
                        CursoRepository cursos, UsuarioService usuarios, VisaoOfertas visao) {
        this.ofertas = ofertas;
        this.matriculas = matriculas;
        this.usuarioRepository = usuarioRepository;
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.visao = visao;
    }

    public List<OfertaResponse> minhasOfertas(String professorId) {
        usuarios.buscarProfessor(professorId);
        return visao.ofertas(ofertas.findByProfessorId(professorId)).stream()
                .sorted(Comparator.comparing(OfertaResponse::semestre, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(o -> o.disciplina().codigo()))
                .toList();
    }

    public List<AlunoDaTurma> alunos(String professorId, String ofertaId) {
        Professor professor = usuarios.buscarProfessor(professorId);
        Oferta oferta = ofertas.findById(ofertaId).filter(professor::leciona)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta"));
        List<Matricula> ativas = matriculas.findByOfertaIdAndStatus(oferta.getId(), StatusMatricula.ATIVA);
        Map<String, Usuario> alunosPorId = new HashMap<>();
        usuarioRepository.findAllById(ativas.stream().map(Matricula::getAlunoId).toList())
                .forEach(u -> alunosPorId.put(u.getId(), u));
        Map<String, String> cursoNome = new HashMap<>();
        cursos.findAll().forEach(c -> cursoNome.put(c.getId(), c.getNome()));
        return ativas.stream()
                .filter(m -> alunosPorId.get(m.getAlunoId()) instanceof Aluno)
                .map(m -> {
                    Aluno a = (Aluno) alunosPorId.get(m.getAlunoId());
                    return new AlunoDaTurma(a.getId(), a.getNome(), a.getMatricula(), a.getEmail(),
                            cursoNome.get(a.getCursoId()), m.getTipo(), m.getCriadaEm());
                })
                .sorted(Comparator.comparing(AlunoDaTurma::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
