package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Inscrição de um aluno em uma oferta. O índice único parcial impede duas matrículas
 * ativas do mesmo aluno na mesma oferta, mesmo com requisições concorrentes.
 */
@Document("matriculas")
@CompoundIndexes({
        @CompoundIndex(name = "matricula_ativa_unica", def = "{'alunoId': 1, 'ofertaId': 1}",
                unique = true, partialFilter = "{ 'status': 'ATIVA' }"),
        @CompoundIndex(name = "matriculas_do_aluno", def = "{'alunoId': 1, 'curriculoId': 1}"),
        @CompoundIndex(name = "matriculas_da_oferta", def = "{'ofertaId': 1, 'status': 1}")
})
public class Matricula {

    @Id
    private String id;
    private String alunoId;
    private String ofertaId;
    private String curriculoId;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.ATIVA;
    private Instant criadaEm;
    private Instant canceladaEm;

    public Matricula() {
    }

    public Matricula(String alunoId, Oferta oferta, TipoMatricula tipo, Instant agora) {
        this.alunoId = alunoId;
        this.ofertaId = oferta.getId();
        this.curriculoId = oferta.getCurriculoId();
        this.tipo = tipo;
        this.criadaEm = agora;
    }

    public boolean estaAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    public boolean pertenceA(String alunoId) {
        return this.alunoId.equals(alunoId);
    }

    public void cancelar(Instant agora) {
        if (!estaAtiva()) {
            throw new RegraNegocioException("Esta matrícula já não está ativa.");
        }
        status = StatusMatricula.CANCELADA;
        canceladaEm = agora;
    }

    /** Chamado no encerramento do período quando a oferta não atingiu o mínimo. */
    public void marcarDisciplinaCancelada(Instant agora) {
        if (estaAtiva()) {
            status = StatusMatricula.DISCIPLINA_CANCELADA;
            canceladaEm = agora;
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getOfertaId() { return ofertaId; }
    public void setOfertaId(String ofertaId) { this.ofertaId = ofertaId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }
    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }
    public Instant getCriadaEm() { return criadaEm; }
    public void setCriadaEm(Instant criadaEm) { this.criadaEm = criadaEm; }
    public Instant getCanceladaEm() { return canceladaEm; }
    public void setCanceladaEm(Instant canceladaEm) { this.canceladaEm = canceladaEm; }
}
