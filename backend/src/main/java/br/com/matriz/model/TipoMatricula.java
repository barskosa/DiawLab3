package br.com.matriz.model;

/** 1ª opção (obrigatória) ou alternativa (optativa). */
public enum TipoMatricula {
    OBRIGATORIA("obrigatórias"),
    OPTATIVA("optativas");

    private final String descricao;

    TipoMatricula(String descricao) {
        this.descricao = descricao;
    }

    public String descricao() {
        return descricao;
    }
}
