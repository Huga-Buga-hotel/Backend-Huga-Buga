package com.hugabuga.api;

import com.hugabuga.api.model.Atividade;
import com.hugabuga.api.model.SessaoAtividade;
import com.hugabuga.api.repository.AtividadeRepository;
import com.hugabuga.api.repository.SessaoAtividadeRepository;
import com.hugabuga.api.service.AtividadeService;
import com.hugabuga.api.service.Util;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sessões das atividades geradas a partir dos horários fixos (V3 + job). Antes, a V2 só criava sessões para os
 * 30 dias seguintes à migração e depois disso não havia mais horários para agendar.
 */
class SessoesAtividadeTest extends IntegrationTestBase {

    @Autowired AtividadeService atividadeService;
    @Autowired AtividadeRepository atividadeRepository;
    @Autowired SessaoAtividadeRepository sessaoRepository;

    private Atividade atividade(String nome) {
        return atividadeRepository.findByAtivaTrue().stream().filter(a -> a.getNome().equals(nome)).findFirst().orElseThrow();
    }

    private List<SessaoAtividade> sessoes(Atividade a, LocalDate de, LocalDate ate) {
        return sessaoRepository.findByAtividadeIdAndInicioBetweenOrderByInicio(a.getId(),
                de.atStartOfDay(Util.FUSO).toOffsetDateTime(), ate.plusDays(1).atStartOfDay(Util.FUSO).toOffsetDateTime());
    }

    /** Simula o banco "velho": as sessões do período sumiram (ou nunca foram criadas). */
    private void apagarSessoes(Atividade a, LocalDate de, LocalDate ate) {
        sessaoRepository.deleteAll(sessoes(a, de, ate));
        sessaoRepository.flush();
    }

    @Test
    void recriaAsSessoesQueFaltamComOsHorariosFixosEVagasLivres() {
        Atividade pintura = atividade("Pintura rupestre"); // 10:30 e 16:00, 12 vagas
        apagarSessoes(pintura, dias(10), dias(20));
        assertTrue(sessoes(pintura, dias(10), dias(20)).isEmpty());

        assertTrue(atividadeService.gerarSessoes() >= 22);

        List<SessaoAtividade> criadas = sessoes(pintura, dias(10), dias(20));
        assertEquals(22, criadas.size()); // 11 dias x 2 horários
        assertTrue(criadas.stream().allMatch(s -> s.getVagasTotais() == 12 && s.getVagasOcupadas() == 0));
        assertEquals(List.of(LocalTime.of(10, 30), LocalTime.of(16, 0)), criadas.stream().limit(2)
                .map(s -> s.getInicio().atZoneSameInstant(Util.FUSO).toLocalTime()).toList());
    }

    @Test
    void naoDuplicaNemMexeNasVagasJaOcupadas() {
        atividadeService.gerarSessoes();
        Atividade pintura = atividade("Pintura rupestre");
        SessaoAtividade s = sessoes(pintura, dias(5), dias(5)).getFirst();
        s.setVagasOcupadas(7);
        sessaoRepository.saveAndFlush(s);

        assertEquals(0, atividadeService.gerarSessoes());
        assertEquals(2, sessoes(pintura, dias(5), dias(5)).size());
        assertEquals(7, sessaoRepository.findById(s.getId()).orElseThrow().getVagasOcupadas());
    }

    @Test
    void cobreOsProximos30DiasESoHorariosFuturos() {
        atividadeService.gerarSessoes();
        Atividade trilha = atividade("Trilha dos mamutes"); // 08:00
        assertEquals(1, sessoes(trilha, dias(30), dias(30)).size());
        assertTrue(sessoes(trilha, dias(31), dias(31)).isEmpty());
        assertTrue(sessoes(trilha, dias(0), dias(0)).stream().allMatch(x -> x.getInicio().isAfter(OffsetDateTime.now())));
    }

    @Test
    void atividadeInativaNaoGanhaSessoes() {
        Atividade lama = atividade("Banho de lama");
        apagarSessoes(lama, dias(1), dias(30));
        lama.setAtiva(false);
        atividadeRepository.saveAndFlush(lama);

        atividadeService.gerarSessoes();

        assertTrue(sessoes(lama, dias(1), dias(30)).isEmpty());
    }
}
