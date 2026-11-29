package br.com.matriz.dto;

import br.com.matriz.model.Curriculo;
import br.com.matriz.model.StatusCurriculo;
import br.com.matriz.model.StatusOferta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class CurriculoDtos {

    private CurriculoDtos() {
    }

    public record CurriculoRequest(
            @NotBlank(message = "Informe o semestre.")
            @Pattern(regexp = "^\\d{4}/[12]$", message = "Use o formato AAAA/1 ou AAAA/2.") String semestre,
            @NotNull(message = "Informe o início do período.") LocalDate inicio,
            @NotNull(message = "Informe o fim do período.") LocalDate fim) {
    }

    public record PeriodoRequest(@NotNull(message = "Informe o início do período.") LocalDate inicio,
                                 @NotNull(message = "Informe o fim do período.") LocalDate fim) {
    }

    public record CurriculoResponse(String id, String semestre, LocalDate inicio, LocalDate fim,
                                    StatusCurriculo status, boolean aceitaMatriculas, long totalOfertas) {
        public static CurriculoResponse de(Curriculo c, LocalDate hoje, long totalOfertas) {
            return new CurriculoResponse(c.getId(), c.getSemestre(), c.getPeriodo().inicio(), c.getPeriodo().fim(),
                    c.getStatus(), c.aceitaMatriculas(hoje), totalOfertas);
        }
    }

    public record OfertaRequest(@NotBlank(message = "Selecione a disciplina.") String disciplinaId,
                                @NotBlank(message = "Selecione o professor.") String professorId) {
    }

    public record ProfessorRequest(@NotBlank(message = "Selecione o professor.") String professorId) {
    }

    public record Resumo(String id, String nome) {
    }

    public record DisciplinaResumo(String id, String codigo, String nome, int creditos, BigDecimal valor,
                                   String cursoId, String cursoNome) {
    }

    public record OfertaResponse(String id, String curriculoId, String semestre, DisciplinaResumo disciplina,
                                 Resumo professor, int inscritos, int vagasRestantes, int minimo, int maximo,
                                 StatusOferta status, boolean possuiVagas) {
    }

    public record EncerramentoResponse(CurriculoResponse curriculo, int ofertasAtivas, int ofertasCanceladas,
                                       int matriculasCanceladas, int alunosNotificados) {
    }
}
