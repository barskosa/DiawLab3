package br.com.matriz.service;

import br.com.matriz.dto.CatalogoDtos.CursoRequest;
import br.com.matriz.dto.CatalogoDtos.CursoResponse;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.Aluno;
import br.com.matriz.model.Curso;
import br.com.matriz.model.Disciplina;
import br.com.matriz.model.Perfil;
import br.com.matriz.repository.CursoRepository;
import br.com.matriz.repository.DisciplinaRepository;
import br.com.matriz.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Manutenção dos cursos (secretaria). */
@Service
public class CursoService {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final UsuarioRepository usuarios;

    public CursoService(CursoRepository cursos, DisciplinaRepository disciplinas, UsuarioRepository usuarios) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
    }

    public List<CursoResponse> listar() {
        Map<String, Long> porCurso = disciplinas.findAll().stream()
                .collect(Collectors.groupingBy(Disciplina::getCursoId, Collectors.counting()));
        return cursos.findAllByOrderByNomeAsc().stream()
                .map(c -> CursoResponse.de(c, porCurso.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    public CursoResponse criar(CursoRequest r) {
        String nome = r.nome().trim();
        if (cursos.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe um curso com o nome \"" + nome + "\".");
        }
        return CursoResponse.de(cursos.save(new Curso(nome, r.creditos())), 0);
    }

    public CursoResponse atualizar(String id, CursoRequest r) {
        Curso curso = buscar(id);
        String nome = r.nome().trim();
        if (!curso.getNome().equalsIgnoreCase(nome) && cursos.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe um curso com o nome \"" + nome + "\".");
        }
        curso.setNome(nome);
        curso.setCreditos(r.creditos());
        return CursoResponse.de(cursos.save(curso), disciplinas.findByCursoIdOrderByCodigoAsc(id).size());
    }

    public void remover(String id) {
        Curso curso = buscar(id);
        if (disciplinas.existsByCursoId(id)) {
            throw new RegraNegocioException("Remova as disciplinas do curso antes de excluí-lo.");
        }
        boolean temAlunos = usuarios.findByPerfilOrderByNomeAsc(Perfil.ALUNO).stream()
                .anyMatch(u -> id.equals(((Aluno) u).getCursoId()));
        if (temAlunos) {
            throw new RegraNegocioException("Há alunos vinculados a este curso.");
        }
        cursos.delete(curso);
    }

    public Curso buscar(String id) {
        return cursos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso"));
    }

    public Map<String, Curso> porId() {
        return cursos.findAll().stream().collect(Collectors.toMap(Curso::getId, Function.identity()));
    }
}
