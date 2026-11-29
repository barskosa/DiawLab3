package br.com.matriz.service;

import br.com.matriz.dto.CatalogoDtos.DisciplinaRequest;
import br.com.matriz.dto.CatalogoDtos.DisciplinaResponse;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.Curso;
import br.com.matriz.model.Disciplina;
import br.com.matriz.repository.DisciplinaRepository;
import br.com.matriz.repository.OfertaRepository;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/** Manutenção das disciplinas que constituem cada curso (secretaria). */
@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final OfertaRepository ofertas;
    private final CursoService cursos;

    public DisciplinaService(DisciplinaRepository disciplinas, OfertaRepository ofertas, CursoService cursos) {
        this.disciplinas = disciplinas;
        this.ofertas = ofertas;
        this.cursos = cursos;
    }

    public List<DisciplinaResponse> listar(String cursoId) {
        Map<String, Curso> porId = cursos.porId();
        List<Disciplina> lista = cursoId == null || cursoId.isBlank()
                ? disciplinas.findAllByOrderByCodigoAsc()
                : disciplinas.findByCursoIdOrderByCodigoAsc(cursoId);
        return lista.stream().map(d -> resposta(d, porId)).toList();
    }

    public DisciplinaResponse criar(DisciplinaRequest r) {
        Curso curso = cursos.buscar(r.cursoId());
        String codigo = r.codigo().trim().toUpperCase();
        if (disciplinas.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + codigo + ".");
        }
        Disciplina d = new Disciplina(codigo, r.nome().trim(), r.creditos(),
                r.valor().setScale(2, RoundingMode.HALF_UP), curso.getId());
        return DisciplinaResponse.de(disciplinas.save(d), curso.getNome());
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest r) {
        Disciplina d = buscar(id);
        Curso curso = cursos.buscar(r.cursoId());
        String codigo = r.codigo().trim().toUpperCase();
        if (!d.getCodigo().equalsIgnoreCase(codigo) && disciplinas.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + codigo + ".");
        }
        d.setCodigo(codigo);
        d.setNome(r.nome().trim());
        d.setCreditos(r.creditos());
        d.setValor(r.valor().setScale(2, RoundingMode.HALF_UP));
        d.setCursoId(curso.getId());
        return DisciplinaResponse.de(disciplinas.save(d), curso.getNome());
    }

    public void remover(String id) {
        Disciplina d = buscar(id);
        if (ofertas.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("A disciplina já foi ofertada em um currículo e não pode ser excluída.");
        }
        disciplinas.delete(d);
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina"));
    }

    private static DisciplinaResponse resposta(Disciplina d, Map<String, Curso> cursos) {
        Curso c = cursos.get(d.getCursoId());
        return DisciplinaResponse.de(d, c == null ? null : c.getNome());
    }
}
