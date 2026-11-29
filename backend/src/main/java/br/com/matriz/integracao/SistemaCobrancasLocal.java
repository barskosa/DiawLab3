package br.com.matriz.integracao;

import br.com.matriz.model.Cobranca;
import br.com.matriz.repository.CobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Clock;

/**
 * Implementação local do sistema de cobranças: recebe a notificação e mantém, no MongoDB,
 * uma cobrança por aluno e semestre.
 */
@Component
public class SistemaCobrancasLocal implements SistemaCobrancas {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasLocal.class);

    private final CobrancaRepository cobrancas;
    private final Clock clock;

    public SistemaCobrancasLocal(CobrancaRepository cobrancas, Clock clock) {
        this.cobrancas = cobrancas;
        this.clock = clock;
    }

    @Override
    public void notificarInscricao(NotificacaoInscricao n) {
        Cobranca cobranca = cobrancas.findByAlunoIdAndCurriculoId(n.alunoId(), n.curriculoId())
                .orElseGet(() -> new Cobranca(n.alunoId(), n.curriculoId(), n.semestre()));
        cobranca.atualizar(n.itens(), n.definitiva(), clock.instant());
        cobrancas.save(cobranca);
        log.info("[cobranças] aluno={} semestre={} itens={} total={} status={}", n.alunoId(), n.semestre(),
                n.itens().size(), cobranca.getValorTotal(), cobranca.getStatus());
    }
}
