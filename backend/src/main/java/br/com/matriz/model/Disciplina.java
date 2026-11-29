package br.com.matriz.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

/** Disciplina do catálogo de um curso. O valor é usado pelo sistema de cobranças. */
@Document("disciplinas")
public class Disciplina {

    @Id
    private String id;
    @Indexed(unique = true)
    private String codigo;
    private String nome;
    private int creditos;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valor;
    @Indexed
    private String cursoId;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, int creditos, BigDecimal valor, String cursoId) {
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.valor = valor;
        this.cursoId = cursoId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
