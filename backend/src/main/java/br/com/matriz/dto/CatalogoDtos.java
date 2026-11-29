package br.com.matriz.dto;

import br.com.matriz.model.Curso;
import br.com.matriz.model.Disciplina;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class CatalogoDtos {

    private CatalogoDtos() {
    }

    public record CursoRequest(
            @NotBlank(message = "Informe o nome do curso.") @Size(max = 120) String nome,
            @Min(value = 1, message = "O curso precisa ter ao menos 1 crédito.")
            @Max(value = 1000, message = "Número de créditos muito alto.") int creditos) {
    }

    public record CursoResponse(String id, String nome, int creditos, long totalDisciplinas) {
        public static CursoResponse de(Curso c, long totalDisciplinas) {
            return new CursoResponse(c.getId(), c.getNome(), c.getCreditos(), totalDisciplinas);
        }
    }

    public record DisciplinaRequest(
            @NotBlank(message = "Informe o código.") @Size(max = 20) String codigo,
            @NotBlank(message = "Informe o nome da disciplina.") @Size(max = 120) String nome,
            @Min(value = 1, message = "Mínimo de 1 crédito.") @Max(value = 20, message = "Máximo de 20 créditos.") int creditos,
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0.00", message = "O valor não pode ser negativo.") BigDecimal valor,
            @NotBlank(message = "Selecione o curso.") String cursoId) {
    }

    public record DisciplinaResponse(String id, String codigo, String nome, int creditos, BigDecimal valor,
                                     String cursoId, String cursoNome) {
        public static DisciplinaResponse de(Disciplina d, String cursoNome) {
            return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor(),
                    d.getCursoId(), cursoNome);
        }
    }
}
