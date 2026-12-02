package com.hugabuga.api.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Três jobs: expiração (a cada 1 min), conclusão (diária, 03:00) e sessões das atividades (ao subir e diária, 03:15).
 * Exige @EnableScheduling na aplicação.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TarefasAgendadas {

    private final ReservaService reservaService;
    private final PagamentoService pagamentoService;
    private final AtividadeService atividadeService;

    /** PENDENTE com expiraEm vencido e Pix vencido viram EXPIRADA (a toca e os lugares do combo voltam a ficar livres). */
    @Scheduled(fixedRate = 60_000)
    public void expirar() {
        try {
            int reservas = reservaService.expirarVencidas();
            int pix = pagamentoService.expirarPixVencidos();
            if (reservas + pix > 0) log.info("Expiração: {} reserva(s) pendente(s), {} Pix vencido(s)", reservas, pix);
        } catch (Exception e) { // um erro não pode derrubar o agendador
            log.error("Falha no job de expiração", e);
        }
    }

    /** CONFIRMADA com check-out passado vira CONCLUIDA (o que libera a avaliação da estadia). */
    @Scheduled(cron = "0 0 3 * * *", zone = "America/Sao_Paulo")
    public void concluir() {
        try {
            int n = reservaService.concluirEstadias();
            log.info("Conclusão: {} estadia(s) concluída(s)", n);
        } catch (Exception e) {
            log.error("Falha no job de conclusão", e);
        }
    }

    /**
     * Cria as sessões das atividades que faltam nos próximos 30 dias (horários fixos em horario_atividade).
     * Roda também ao subir: um banco criado há mais de um mês volta a ter horários na hora.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 15 3 * * *", zone = "America/Sao_Paulo")
    public void gerarSessoes() {
        try {
            int n = atividadeService.gerarSessoes();
            log.info("Sessões de atividades: {} nova(s)", n);
        } catch (Exception e) {
            log.error("Falha no job de sessões de atividades", e);
        }
    }
}
