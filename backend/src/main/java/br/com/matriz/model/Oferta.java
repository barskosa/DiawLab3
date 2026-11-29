package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Disciplina ofertada em um currículo (semestre), com professor responsável e controle de
 * vagas. O campo {@link #versao} garante, por bloqueio otimista, que duas inscrições
 * simultâneas não ultrapassem o limite de 60 alunos.
 */
@Document("ofertas")
@CompoundIndex(name = "disciplina_por_curriculo", def = "{'curriculoId': 1, 'disciplinaId': 1}", unique = true)
public class Oferta {

    public static final int MINIMO_ALUNOS = 3;
    public static final int MAXIMO_ALUNOS = 60;

    @Id
    private String id;
    @Indexed
    private String curriculoId;
    private String disciplinaId;
    @Indexed
    private String professorId;
    private int inscritos;
    private StatusOferta status = StatusOferta.ABERTA;
    @Version
    private Long versao;

    public Oferta() {
    }

    public Oferta(String curriculoId, String disciplinaId, String professorId) {
        this.curriculoId = curriculoId;
        this.disciplinaId = disciplinaId;
        this.professorId = professorId;
    }

    public boolean possuiVagas() {
        return status == StatusOferta.ABERTA && inscritos < MAXIMO_ALUNOS;
    }

    public int vagasRestantes() {
        return Math.max(0, MAXIMO_ALUNOS - inscritos);
    }

    /** Ocupa uma vaga; ao atingir 60 alunos as inscrições são encerradas. */
    public void registrarInscricao() {
        if (status == StatusOferta.LOTADA || inscritos >= MAXIMO_ALUNOS) {
            throw new RegraNegocioException("Inscrições encerradas: a disciplina atingiu " + MAXIMO_ALUNOS + " alunos.");
        }
        if (status != StatusOferta.ABERTA) {
            throw new RegraNegocioException("Esta disciplina não está recebendo inscrições.");
        }
        inscritos++;
        if (inscritos == MAXIMO_ALUNOS) {
            status = StatusOferta.LOTADA;
        }
    }

    /** Libera a vaga de um cancelamento; uma oferta lotada volta a aceitar inscrições. */
    public void liberarVaga() {
        if (inscritos > 0) {
            inscritos--;
        }
        if (status == StatusOferta.LOTADA) {
            status = StatusOferta.ABERTA;
        }
    }

    /** Fim do período: ativa com pelo menos 3 alunos, caso contrário cancela. */
    public void consolidar() {
        if (status == StatusOferta.ABERTA || status == StatusOferta.LOTADA) {
            status = inscritos >= MINIMO_ALUNOS ? StatusOferta.ATIVA : StatusOferta.CANCELADA;
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }
    public StatusOferta getStatus() { return status; }
    public void setStatus(StatusOferta status) { this.status = status; }
    public Long getVersao() { return versao; }
    public void setVersao(Long versao) { this.versao = versao; }
}
