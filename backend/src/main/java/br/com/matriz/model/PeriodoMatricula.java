package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;

import java.time.LocalDate;

/** Intervalo (inclusivo) em que alunos podem se matricular ou cancelar matrículas. */
public record PeriodoMatricula(LocalDate inicio, LocalDate fim) {

    public PeriodoMatricula {
        if (inicio == null || fim == null) {
            throw new RegraNegocioException("Informe o início e o fim do período de matrículas.");
        }
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("O fim do período de matrículas deve ser igual ou posterior ao início.");
        }
    }

    public boolean contem(LocalDate data) {
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }

    public boolean terminouAntesDe(LocalDate data) {
        return fim.isBefore(data);
    }
}
