package br.com.matriz.service;

import br.com.matriz.dto.CurriculoDtos.DisciplinaResumo;
import br.com.matriz.dto.CurriculoDtos.OfertaResponse;
import br.com.matriz.dto.CurriculoDtos.Resumo;
import br.com.matriz.dto.MatriculaDtos.MatriculaResponse;
import br.com.matriz.model.*;
import br.com.matriz.repository.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Monta as respostas de ofertas e matrículas carregando disciplinas, cursos, professores e
 * currículos em lote (evita uma consulta por item).
 */
@Component
public class VisaoOfertas {

    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final UsuarioRepository usuarios;
    private final CurriculoRepository curriculos;
    private final OfertaRepository ofertas;

    public VisaoOfertas(DisciplinaRepository disciplinas, CursoRepository cursos, UsuarioRepository usuarios,
                        CurriculoRepository curriculos, OfertaRepository ofertas) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.curriculos = curriculos;
        this.ofertas = ofertas;
    }

    public List<OfertaResponse> ofertas(Collection<Oferta> lista) {
        var ctx = new Contexto(lista);
        return lista.stream().map(ctx::oferta)
                .sorted(Comparator.comparing(o -> o.disciplina().codigo()))
                .toList();
    }

    public OfertaResponse oferta(Oferta oferta) {
        return ofertas(List.of(oferta)).getFirst();
    }

    public List<MatriculaResponse> matriculas(List<Matricula> lista) {
        Map<String, Oferta> porId = ofertas.findAllById(lista.stream().map(Matricula::getOfertaId).distinct().toList())
                .stream().collect(Collectors.toMap(Oferta::getId, Function.identity()));
        var ctx = new Contexto(porId.values());
        return lista.stream()
                .filter(m -> porId.containsKey(m.getOfertaId()))
                .map(m -> new MatriculaResponse(m.getId(), m.getTipo(), m.getStatus(), m.getCriadaEm(),
                        m.getCanceladaEm(), ctx.oferta(porId.get(m.getOfertaId()))))
                .toList();
    }

    public MatriculaResponse matricula(Matricula m) {
        return matriculas(List.of(m)).getFirst();
    }

    private final class Contexto {
        final Map<String, Disciplina> disciplinasPorId;
        final Map<String, Curso> cursosPorId;
        final Map<String, Usuario> professoresPorId;
        final Map<String, Curriculo> curriculosPorId;

        Contexto(Collection<Oferta> lista) {
            disciplinasPorId = porId(disciplinas.findAllById(ids(lista, Oferta::getDisciplinaId)), Disciplina::getId);
            cursosPorId = porId(cursos.findAllById(disciplinasPorId.values().stream()
                    .map(Disciplina::getCursoId).distinct().toList()), Curso::getId);
            professoresPorId = porId(usuarios.findAllById(ids(lista, Oferta::getProfessorId)), Usuario::getId);
            curriculosPorId = porId(curriculos.findAllById(ids(lista, Oferta::getCurriculoId)), Curriculo::getId);
        }

        OfertaResponse oferta(Oferta o) {
            Disciplina d = disciplinasPorId.get(o.getDisciplinaId());
            Curso c = d == null ? null : cursosPorId.get(d.getCursoId());
            Usuario p = professoresPorId.get(o.getProfessorId());
            Curriculo cur = curriculosPorId.get(o.getCurriculoId());
            var disciplina = d == null
                    ? new DisciplinaResumo(o.getDisciplinaId(), "?", "Disciplina removida", 0, null, null, null)
                    : new DisciplinaResumo(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor(),
                    d.getCursoId(), c == null ? null : c.getNome());
            return new OfertaResponse(o.getId(), o.getCurriculoId(), cur == null ? null : cur.getSemestre(), disciplina,
                    new Resumo(o.getProfessorId(), p == null ? "—" : p.getNome()), o.getInscritos(),
                    o.vagasRestantes(), Oferta.MINIMO_ALUNOS, Oferta.MAXIMO_ALUNOS, o.getStatus(), o.possuiVagas());
        }
    }

    private static <T> List<String> ids(Collection<T> lista, Function<T, String> id) {
        return lista.stream().map(id).filter(Objects::nonNull).distinct().toList();
    }

    private static <T> Map<String, T> porId(Iterable<T> itens, Function<T, String> id) {
        Map<String, T> mapa = new HashMap<>();
        itens.forEach(i -> mapa.put(id.apply(i), i));
        return mapa;
    }
}
