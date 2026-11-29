package br.com.matriz.model;

/** Situação de uma matrícula do aluno. */
public enum StatusMatricula {
    /** Matrícula válida. */
    ATIVA,
    /** Cancelada pelo próprio aluno durante o período. */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de alunos e foi cancelada. */
    DISCIPLINA_CANCELADA
}
