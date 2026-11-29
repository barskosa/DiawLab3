package br.com.matriz.service;

import br.com.matriz.dto.CobrancaDtos.CobrancaResponse;
import br.com.matriz.integracao.NotificacaoInscricao;
import br.com.matriz.integracao.SistemaCobrancas;
import br.com.matriz.model.*;
import br.com.matriz.repository.*;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Monta a notificação enviada ao sistema de cobranças com as disciplinas ativas do aluno no
 * semestre e expõe as cobranças para consulta.
 */
@Service
public class CobrancaService {

    private final SistemaCobrancas sistemaCobrancas;
    private final CobrancaRepository cobrancas;
    private final MatriculaRepository matriculas;
    private final OfertaRepository ofertas;
    private final DisciplinaRepository disciplinas;
    private final UsuarioRepository usuarios;

    public CobrancaService(SistemaCobrancas sistemaCobrancas, CobrancaRepository cobrancas,
                           MatriculaRepository matriculas, OfertaRepository ofertas,
                           DisciplinaRepository disciplinas, UsuarioRepository usuarios) {
        this.sistemaCobrancas = sistemaCobrancas;
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.ofertas = ofertas;
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
    }

    /** Notifica o sistema de cobranças com o retrato atual das matrículas do aluno no semestre. */
    public void notificar(String alunoId, Curriculo curriculo, boolean definitiva) {
        List<Matricula> ativas = matriculas.findByAlunoIdAndCurriculoIdAndStatus(alunoId, curriculo.getId(),
                StatusMatricula.ATIVA);
        Map<String, Oferta> ofertasPorId = new HashMap<>();
        ofertas.findAllById(ativas.stream().map(Matricula::getOfertaId).toList())
                .forEach(o -> ofertasPorId.put(o.getId(), o));
        Map<String, Disciplina> disciplinasPorId = new HashMap<>();
        disciplinas.findAllById(ofertasPorId.values().stream().map(Oferta::getDisciplinaId).toList())
                .forEach(d -> disciplinasPorId.put(d.getId(), d));

        List<ItemCobranca> itens = ativas.stream()
                .filter(m -> ofertasPorId.containsKey(m.getOfertaId()))
                .map(m -> {
                    Disciplina d = disciplinasPorId.get(ofertasPorId.get(m.getOfertaId()).getDisciplinaId());
                    return new ItemCobranca(m.getOfertaId(), d.getCodigo(), d.getNome(), d.getCreditos(),
                            m.getTipo(), d.getValor());
                })
                .toList();
        sistemaCobrancas.notificarInscricao(
                new NotificacaoInscricao(alunoId, curriculo.getId(), curriculo.getSemestre(), itens, definitiva));
    }

    public Optional<CobrancaResponse> doAluno(String alunoId, String curriculoId) {
        return cobrancas.findByAlunoIdAndCurriculoId(alunoId, curriculoId).map(this::resposta);
    }

    public List<CobrancaResponse> historicoDoAluno(String alunoId) {
        return cobrancas.findByAlunoIdOrderBySemestreDesc(alunoId).stream().map(this::resposta).toList();
    }

    public List<CobrancaResponse> todas() {
        Map<String, Usuario> alunos = new HashMap<>();
        usuarios.findByPerfilOrderByNomeAsc(Perfil.ALUNO).forEach(u -> alunos.put(u.getId(), u));
        return cobrancas.findAllByOrderBySemestreDescAtualizadaEmDesc().stream()
                .map(c -> resposta(c, alunos.get(c.getAlunoId())))
                .toList();
    }

    private CobrancaResponse resposta(Cobranca c) {
        return resposta(c, usuarios.findById(c.getAlunoId()).orElse(null));
    }

    private static CobrancaResponse resposta(Cobranca c, Usuario u) {
        String nome = u == null ? "Aluno removido" : u.getNome();
        String matricula = u instanceof Aluno a ? a.getMatricula() : null;
        return CobrancaResponse.de(c, nome, matricula);
    }
}
