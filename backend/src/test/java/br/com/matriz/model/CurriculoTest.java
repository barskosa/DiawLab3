package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CurriculoTest {

    private final LocalDate hoje = LocalDate.of(2026, 11, 29);

    @Test
    void aceitaMatriculasSomenteAbertoEDentroDoPeriodo() {
        Curriculo c = new Curriculo("2027/1", new PeriodoMatricula(hoje.minusDays(1), hoje.plusDays(1)));
        assertFalse(c.aceitaMatriculas(hoje), "em preparação");
        c.abrirMatriculas();
        assertTrue(c.aceitaMatriculas(hoje));
        assertFalse(c.aceitaMatriculas(hoje.plusDays(2)), "depois do fim");
        assertFalse(c.aceitaMatriculas(hoje.minusDays(2)), "antes do início");
        c.encerrarMatriculas(Instant.now());
        assertFalse(c.aceitaMatriculas(hoje));
        assertThrows(RegraNegocioException.class, () -> c.validarAceitaMatriculas(hoje));
    }

    @Test
    void cicloDeVidaNaoPodeSerInvertido() {
        Curriculo c = new Curriculo("2027/1", new PeriodoMatricula(hoje, hoje));
        assertThrows(RegraNegocioException.class, () -> c.encerrarMatriculas(Instant.now()));
        c.abrirMatriculas();
        assertThrows(RegraNegocioException.class, c::abrirMatriculas);
        c.encerrarMatriculas(Instant.now());
        assertFalse(c.podeSerAlterado());
    }

    @Test
    void periodoComFimAntesDoInicioEhInvalido() {
        assertThrows(RegraNegocioException.class, () -> new PeriodoMatricula(hoje, hoje.minusDays(1)));
    }

    @Test
    void cobrancaRecalculaTotalAcadaNotificacao() {
        Cobranca c = new Cobranca("aluno", "cur", "2027/1");
        c.atualizar(List.of(item("100.00"), item("250.50")), false, Instant.now());
        assertEquals(new BigDecimal("350.50"), c.getValorTotal());
        assertEquals(StatusCobranca.PREVIA, c.getStatus());
        c.atualizar(List.of(item("100.00")), true, Instant.now());
        assertEquals(new BigDecimal("100.00"), c.getValorTotal());
        assertEquals(StatusCobranca.EMITIDA, c.getStatus());
        assertEquals(2, c.getNotificacoes());
    }

    private static ItemCobranca item(String valor) {
        return new ItemCobranca("o", "COD", "Disciplina", 4, TipoMatricula.OBRIGATORIA, new BigDecimal(valor));
    }
}
