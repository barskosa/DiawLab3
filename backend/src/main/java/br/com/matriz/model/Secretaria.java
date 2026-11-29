package br.com.matriz.model;

import org.springframework.data.annotation.TypeAlias;

/** Usuário da secretaria: mantém cursos, disciplinas, usuários e currículos. */
@TypeAlias("secretaria")
public class Secretaria extends Usuario {

    private String setor;

    public Secretaria() {
        setPerfil(Perfil.SECRETARIA);
    }

    public Secretaria(String nome, String login, String email, String setor) {
        super(nome, login, email, Perfil.SECRETARIA);
        this.setor = setor;
    }

    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }
}
