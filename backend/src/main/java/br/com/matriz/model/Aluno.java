package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.springframework.data.annotation.TypeAlias;

import java.util.List;

/** Aluno: pode se matricular em 4 disciplinas obrigatórias e 2 optativas por semestre. */
@TypeAlias("aluno")
public class Aluno extends Usuario {

    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private String matricula;
    private String cursoId;

    public Aluno() {
        setPerfil(Perfil.ALUNO);
    }

    public Aluno(String nome, String login, String email, String matricula, String cursoId) {
        super(nome, login, email, Perfil.ALUNO);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    /**
     * Verifica se o aluno ainda pode se matricular na oferta, considerando as matrículas
     * ativas que ele já possui no mesmo semestre.
     */
    public void validarNovaMatricula(String ofertaId, TipoMatricula tipo, List<Matricula> ativasNoSemestre) {
        if (ativasNoSemestre.stream().anyMatch(m -> m.getOfertaId().equals(ofertaId))) {
            throw new RegraNegocioException("Você já está matriculado(a) nesta disciplina.");
        }
        long doTipo = ativasNoSemestre.stream().filter(m -> m.getTipo() == tipo).count();
        int limite = limitePara(tipo);
        if (doTipo >= limite) {
            throw new RegraNegocioException("Limite de " + limite + " disciplinas "
                    + tipo.descricao() + " atingido para este semestre.");
        }
    }

    public static int limitePara(TipoMatricula tipo) {
        return tipo == TipoMatricula.OBRIGATORIA ? MAX_OBRIGATORIAS : MAX_OPTATIVAS;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
