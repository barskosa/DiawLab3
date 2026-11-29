package br.com.matriz.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Cobrança mantida pelo sistema de cobranças: uma por aluno e semestre, atualizada a cada
 * notificação enviada pelo sistema de matrículas.
 */
@Document("cobrancas")
@CompoundIndex(name = "cobranca_por_aluno_semestre", def = "{'alunoId': 1, 'curriculoId': 1}", unique = true)
public class Cobranca {

    @Id
    private String id;
    private String alunoId;
    private String curriculoId;
    private String semestre;
    private List<ItemCobranca> itens = new ArrayList<>();
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private StatusCobranca status = StatusCobranca.PREVIA;
    private int notificacoes;
    private Instant atualizadaEm;

    public Cobranca() {
    }

    public Cobranca(String alunoId, String curriculoId, String semestre) {
        this.alunoId = alunoId;
        this.curriculoId = curriculoId;
        this.semestre = semestre;
    }

    /** Substitui os itens pelo retrato atual das matrículas e recalcula o total. */
    public void atualizar(List<ItemCobranca> novosItens, boolean definitiva, Instant agora) {
        itens = new ArrayList<>(novosItens);
        valorTotal = itens.stream().map(ItemCobranca::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
        status = definitiva ? StatusCobranca.EMITIDA : StatusCobranca.PREVIA;
        notificacoes++;
        atualizadaEm = agora;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<ItemCobranca> getItens() { return itens; }
    public void setItens(List<ItemCobranca> itens) { this.itens = itens; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public StatusCobranca getStatus() { return status; }
    public void setStatus(StatusCobranca status) { this.status = status; }
    public int getNotificacoes() { return notificacoes; }
    public void setNotificacoes(int notificacoes) { this.notificacoes = notificacoes; }
    public Instant getAtualizadaEm() { return atualizadaEm; }
    public void setAtualizadaEm(Instant atualizadaEm) { this.atualizadaEm = atualizadaEm; }
}
