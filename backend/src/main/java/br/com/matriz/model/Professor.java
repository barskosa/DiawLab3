package br.com.matriz.model;

import org.springframework.data.annotation.TypeAlias;

/** Professor: consulta os alunos matriculados nas ofertas sob sua responsabilidade. */
@TypeAlias("professor")
public class Professor extends Usuario {

    private String departamento;

    public Professor() {
        setPerfil(Perfil.PROFESSOR);
    }

    public Professor(String nome, String login, String email, String departamento) {
        super(nome, login, email, Perfil.PROFESSOR);
        this.departamento = departamento;
    }

    /** O professor só pode ver alunos das ofertas que leciona. */
    public boolean leciona(Oferta oferta) {
        return getId() != null && getId().equals(oferta.getProfessorId());
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
