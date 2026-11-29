package br.com.matriz.dto;

import br.com.matriz.model.Aluno;
import br.com.matriz.model.Perfil;
import br.com.matriz.model.Professor;
import br.com.matriz.model.Secretaria;
import br.com.matriz.model.Usuario;

/** Representação pública de um usuário (nunca expõe o hash da senha). */
public record UsuarioResponse(
        String id,
        String nome,
        String login,
        String email,
        Perfil perfil,
        String matricula,
        String cursoId,
        String departamento,
        String setor) {

    public static UsuarioResponse de(Usuario u) {
        String matricula = null, cursoId = null, departamento = null, setor = null;
        switch (u) {
            case Aluno a -> { matricula = a.getMatricula(); cursoId = a.getCursoId(); }
            case Professor p -> departamento = p.getDepartamento();
            case Secretaria s -> setor = s.getSetor();
            default -> { }
        }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getEmail(), u.getPerfil(),
                matricula, cursoId, departamento, setor);
    }
}
