package br.com.matriz.dto;

import br.com.matriz.dto.CurriculoDtos.CurriculoResponse;
import br.com.matriz.dto.CurriculoDtos.OfertaResponse;
import br.com.matriz.model.StatusMatricula;
import br.com.matriz.model.TipoMatricula;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class MatriculaDtos {

    private MatriculaDtos() {
    }

    public record MatriculaRequest(@NotBlank(message = "Selecione a disciplina.") String ofertaId,
                                   @NotNull(message = "Informe se é obrigatória ou optativa.") TipoMatricula tipo) {
    }

    public record MatriculaResponse(String id, TipoMatricula tipo, StatusMatricula status, Instant criadaEm,
                                    Instant canceladaEm, OfertaResponse oferta) {
    }

    public record Limite(int usadas, int maximo) {
    }

    public record PainelAlunoResponse(CurriculoResponse curriculo, List<OfertaResponse> ofertas,
                                      List<MatriculaResponse> matriculas, Limite obrigatorias, Limite optativas,
                                      CobrancaDtos.CobrancaResponse cobranca) {
    }

    /** Linha da lista de alunos que o professor vê em cada disciplina. */
    public record AlunoDaTurma(String id, String nome, String matricula, String email, String curso,
                               TipoMatricula tipo, Instant matriculadoEm) {
    }
}
