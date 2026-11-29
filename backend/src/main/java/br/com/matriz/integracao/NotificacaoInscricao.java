package br.com.matriz.integracao;

import br.com.matriz.model.ItemCobranca;

import java.util.List;

/**
 * Mensagem enviada ao sistema de cobranças após o aluno se inscrever (ou cancelar) em um
 * semestre. {@code definitiva} indica que o período de matrículas foi encerrado.
 */
public record NotificacaoInscricao(String alunoId, String curriculoId, String semestre,
                                   List<ItemCobranca> itens, boolean definitiva) {
}
