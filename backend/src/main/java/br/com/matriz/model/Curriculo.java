package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Currículo gerado pela secretaria para um semestre: reúne as ofertas de disciplinas e o
 * período em que as matrículas ficam abertas.
 */
@Document("curriculos")
public class Curriculo {

    @Id
    private String id;
    @Indexed(unique = true)
    private String semestre;
    private PeriodoMatricula periodo;
    private StatusCurriculo status = StatusCurriculo.EM_PREPARACAO;
    private Instant encerradoEm;

    public Curriculo() {
    }

    public Curriculo(String semestre, PeriodoMatricula periodo) {
        this.semestre = semestre;
        this.periodo = periodo;
    }

    public void abrirMatriculas() {
        if (status != StatusCurriculo.EM_PREPARACAO) {
            throw new RegraNegocioException("Somente currículos em preparação podem abrir matrículas.");
        }
        status = StatusCurriculo.MATRICULAS_ABERTAS;
    }

    public void encerrarMatriculas(Instant agora) {
        if (status != StatusCurriculo.MATRICULAS_ABERTAS) {
            throw new RegraNegocioException("O período de matrículas deste semestre não está aberto.");
        }
        status = StatusCurriculo.MATRICULAS_ENCERRADAS;
        encerradoEm = agora;
    }

    /** Matrículas e cancelamentos só valem com o período aberto e dentro das datas. */
    public boolean aceitaMatriculas(LocalDate hoje) {
        return status == StatusCurriculo.MATRICULAS_ABERTAS && periodo.contem(hoje);
    }

    public void validarAceitaMatriculas(LocalDate hoje) {
        if (!aceitaMatriculas(hoje)) {
            throw new RegraNegocioException("Fora do período de matrículas do semestre " + semestre + ".");
        }
    }

    public boolean podeSerAlterado() {
        return status != StatusCurriculo.MATRICULAS_ENCERRADAS;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public PeriodoMatricula getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoMatricula periodo) { this.periodo = periodo; }
    public StatusCurriculo getStatus() { return status; }
    public void setStatus(StatusCurriculo status) { this.status = status; }
    public Instant getEncerradoEm() { return encerradoEm; }
    public void setEncerradoEm(Instant encerradoEm) { this.encerradoEm = encerradoEm; }
}
