package br.com.matriz.config;

import br.com.matriz.service.CurriculoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * "No final do período de matrículas": encerra automaticamente os semestres cujo período
 * terminou (na inicialização e todos os dias às 00:05), ativando ou cancelando as disciplinas.
 */
@Configuration
@EnableScheduling
public class EncerramentoAgendado {

    private static final Logger log = LoggerFactory.getLogger(EncerramentoAgendado.class);

    private final CurriculoService curriculos;

    public EncerramentoAgendado(CurriculoService curriculos) {
        this.curriculos = curriculos;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "${app.encerramento.cron:0 5 0 * * *}")
    public void encerrarPeriodosVencidos() {
        int encerrados = curriculos.encerrarVencidos();
        if (encerrados > 0) {
            log.info("{} período(s) de matrícula encerrado(s) automaticamente.", encerrados);
        }
    }
}
