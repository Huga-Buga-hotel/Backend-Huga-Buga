package com.hugabuga.api.repository;

import com.hugabuga.api.model.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.*;
import java.util.*;

public interface SessaoAtividadeRepository extends JpaRepository<SessaoAtividade, UUID> {

    List<SessaoAtividade> findByInicioGreaterThanEqualAndInicioLessThanOrderByInicio(OffsetDateTime de, OffsetDateTime ate);
    List<SessaoAtividade> findByAtividadeIdAndInicioBetweenOrderByInicio(UUID atividadeId,
                                                                         OffsetDateTime de, OffsetDateTime ate);

    /**
     * Atômico: só ocupa se ainda couber. Retorna 0 linhas se esgotou (ninguém vende a mesma vaga duas vezes).
     * clearAutomatically: depois do UPDATE, uma nova leitura traz o valor real do banco.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update SessaoAtividade s set s.vagasOcupadas = s.vagasOcupadas + :qtd
            where s.id = :id and s.vagasOcupadas + :qtd <= s.vagasTotais
            """)
    int ocuparVagas(@Param("id") UUID id, @Param("qtd") int qtd);

    /**
     * Cria as sessões que faltam entre {@code de} e {@code ate} (inclusive) a partir dos horários fixos de cada
     * atividade ativa (tabela horario_atividade). Só horários ainda no futuro. Idempotente: sessão que já existe
     * (mesma atividade e início) fica como está, com as vagas já ocupadas. Retorna quantas foram criadas.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT INTO sessao_atividade (atividade_id, inicio, vagas_totais, vagas_ocupadas)
            SELECT h.atividade_id, (d.dia + h.hora) AT TIME ZONE 'America/Sao_Paulo', h.vagas, 0
            FROM horario_atividade h
            JOIN atividade a ON a.id = h.atividade_id AND a.ativa
            CROSS JOIN generate_series(CAST(:de AS date), CAST(:ate AS date), interval '1 day') AS g(d)
            CROSS JOIN LATERAL (SELECT CAST(g.d AS date) AS dia) AS d
            WHERE (d.dia + h.hora) AT TIME ZONE 'America/Sao_Paulo' > now()
            ON CONFLICT (atividade_id, inicio) DO NOTHING
            """, nativeQuery = true)
    int gerarSessoes(@Param("de") LocalDate de, @Param("ate") LocalDate ate);

    /** Devolve vagas sem nunca passar de zero. */
    @Modifying(flushAutomatically = true)
    @Query("""
            update SessaoAtividade s set s.vagasOcupadas = s.vagasOcupadas - :qtd
            where s.id = :id and s.vagasOcupadas - :qtd >= 0
            """)
    int liberarVagas(@Param("id") UUID id, @Param("qtd") int qtd);
}
