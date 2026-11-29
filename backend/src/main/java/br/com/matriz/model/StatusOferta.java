package br.com.matriz.model;

/** Situação de uma disciplina ofertada no semestre. */
public enum StatusOferta {
    /** Recebendo inscrições. */
    ABERTA,
    /** Atingiu 60 alunos: inscrições encerradas. */
    LOTADA,
    /** Período encerrado com pelo menos 3 alunos: vai ocorrer no semestre. */
    ATIVA,
    /** Período encerrado com menos de 3 alunos: não vai ocorrer. */
    CANCELADA
}
