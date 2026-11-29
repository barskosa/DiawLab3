package br.com.matriz.dto;

import br.com.matriz.dto.CurriculoDtos.Resumo;
import br.com.matriz.model.Cobranca;
import br.com.matriz.model.ItemCobranca;
import br.com.matriz.model.StatusCobranca;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class CobrancaDtos {

    private CobrancaDtos() {
    }

    public record CobrancaResponse(String id, Resumo aluno, String matricula, String semestre,
                                   List<ItemCobranca> itens, BigDecimal valorTotal, StatusCobranca status,
                                   int notificacoes, Instant atualizadaEm) {
        public static CobrancaResponse de(Cobranca c, String alunoNome, String matricula) {
            return new CobrancaResponse(c.getId(), new Resumo(c.getAlunoId(), alunoNome), matricula, c.getSemestre(),
                    c.getItens(), c.getValorTotal(), c.getStatus(), c.getNotificacoes(), c.getAtualizadaEm());
        }
    }
}
