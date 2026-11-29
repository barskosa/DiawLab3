package br.com.matriz.service;

import br.com.matriz.exception.RecursoNaoEncontradoException;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.Oferta;
import br.com.matriz.repository.OfertaRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Aplica uma alteração em uma oferta com bloqueio otimista: se outra requisição alterou a
 * oferta no meio do caminho (ex.: duas inscrições simultâneas na última vaga), recarrega e
 * aplica de novo a regra de domínio, que decide se a vaga ainda existe.
 */
@Component
public class AtualizadorOferta {

    private static final int TENTATIVAS = 8;

    private final OfertaRepository ofertas;

    public AtualizadorOferta(OfertaRepository ofertas) {
        this.ofertas = ofertas;
    }

    public Oferta alterar(String ofertaId, Consumer<Oferta> alteracao) {
        for (int tentativa = 1; ; tentativa++) {
            Oferta oferta = ofertas.findById(ofertaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta"));
            alteracao.accept(oferta);
            try {
                return ofertas.save(oferta);
            } catch (OptimisticLockingFailureException e) {
                if (tentativa >= TENTATIVAS) {
                    throw new RegraNegocioException("Muitas inscrições simultâneas nesta disciplina. Tente novamente.");
                }
            }
        }
    }
}
