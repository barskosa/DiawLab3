package br.com.matriz.integracao;

/**
 * Porta de saída para o sistema de cobranças (sistema externo ao de matrículas).
 * Trocar a implementação permite integrar com um serviço real sem alterar as regras de matrícula.
 */
public interface SistemaCobrancas {

    void notificarInscricao(NotificacaoInscricao notificacao);
}
