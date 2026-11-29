package br.com.matriz.service;

import br.com.matriz.dto.UsuarioRequest;
import br.com.matriz.dto.UsuarioResponse;
import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.*;
import br.com.matriz.repository.MatriculaRepository;
import br.com.matriz.repository.OfertaRepository;
import br.com.matriz.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Manutenção de alunos, professores e usuários da secretaria (secretaria). */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final MatriculaRepository matriculas;
    private final OfertaRepository ofertas;
    private final CursoService cursos;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, MatriculaRepository matriculas, OfertaRepository ofertas,
                          CursoService cursos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.matriculas = matriculas;
        this.ofertas = ofertas;
        this.cursos = cursos;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar(Perfil perfil) {
        List<Usuario> lista = perfil == null
                ? usuarios.findAll().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList()
                : usuarios.findByPerfilOrderByNomeAsc(perfil);
        return lista.stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse criar(UsuarioRequest r) {
        String login = r.login().trim().toLowerCase();
        if (usuarios.existsByLogin(login)) {
            throw new RegraNegocioException("O login \"" + login + "\" já está em uso.");
        }
        if (r.senha() == null || r.senha().isBlank()) {
            throw new RegraNegocioException("Informe uma senha para o novo usuário.");
        }
        Usuario u = switch (r.perfil()) {
            case ALUNO -> new Aluno();
            case PROFESSOR -> new Professor();
            case SECRETARIA -> new Secretaria();
        };
        preencher(u, r, login);
        u.definirSenha(r.senha(), encoder);
        return UsuarioResponse.de(usuarios.save(u));
    }

    public UsuarioResponse atualizar(String id, UsuarioRequest r) {
        Usuario u = buscar(id);
        if (u.getPerfil() != r.perfil()) {
            throw new RegraNegocioException("O perfil de um usuário não pode ser alterado.");
        }
        String login = r.login().trim().toLowerCase();
        if (!u.getLogin().equals(login) && usuarios.existsByLogin(login)) {
            throw new RegraNegocioException("O login \"" + login + "\" já está em uso.");
        }
        preencher(u, r, login);
        if (r.senha() != null && !r.senha().isBlank()) {
            u.definirSenha(r.senha(), encoder);
        }
        return UsuarioResponse.de(usuarios.save(u));
    }

    public void remover(String id, String solicitanteId) {
        Usuario u = buscar(id);
        if (u.getId().equals(solicitanteId)) {
            throw new RegraNegocioException("Você não pode excluir o próprio usuário.");
        }
        if (u instanceof Aluno && matriculas.existsByAlunoIdAndStatus(id, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("O aluno possui matrículas ativas.");
        }
        if (u instanceof Professor && ofertas.existsByProfessorId(id)) {
            throw new RegraNegocioException("O professor é responsável por disciplinas ofertadas.");
        }
        usuarios.delete(u);
    }

    public Usuario buscar(String id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário"));
    }

    public Aluno buscarAluno(String id) {
        if (buscar(id) instanceof Aluno a) {
            return a;
        }
        throw new RecursoNaoEncontradoException("Aluno");
    }

    public Professor buscarProfessor(String id) {
        if (buscar(id) instanceof Professor p) {
            return p;
        }
        throw new RecursoNaoEncontradoException("Professor");
    }

    private void preencher(Usuario u, UsuarioRequest r, String login) {
        u.setNome(r.nome().trim());
        u.setLogin(login);
        u.setEmail(r.email() == null || r.email().isBlank() ? null : r.email().trim().toLowerCase());
        switch (u) {
            case Aluno a -> {
                if (r.matricula() == null || r.matricula().isBlank()) {
                    throw new RegraNegocioException("Informe o número de matrícula do aluno.");
                }
                if (r.cursoId() == null || r.cursoId().isBlank()) {
                    throw new RegraNegocioException("Selecione o curso do aluno.");
                }
                a.setMatricula(r.matricula().trim());
                a.setCursoId(cursos.buscar(r.cursoId()).getId());
            }
            case Professor p -> p.setDepartamento(r.departamento());
            case Secretaria s -> s.setSetor(r.setor());
            default -> throw new IllegalStateException();
        }
    }
}
