-- =====================================================================
-- Huga Buga Hotel - horários fixos das atividades
-- A V2 criava as sessões uma única vez, para os 30 dias seguintes à migração: depois disso a tela de
-- Experiências ficava vazia. Agora cada atividade tem seus horários aqui e o job
-- TarefasAgendadas.gerarSessoes cria as sessões que faltarem nos próximos dias (ao subir e todo dia).
-- =====================================================================
CREATE TABLE horario_atividade (
    id           uuid    PRIMARY KEY DEFAULT gen_random_uuid(),
    atividade_id uuid    NOT NULL REFERENCES atividade (id) ON DELETE CASCADE,
    hora         time    NOT NULL,   -- horário local (America/Sao_Paulo)
    vagas        integer NOT NULL,
    CONSTRAINT uk_horario_atividade UNIQUE (atividade_id, hora),
    CONSTRAINT ck_horario_atividade_vagas CHECK (vagas > 0)
);

-- Os mesmos horários e vagas usados na carga da V2
INSERT INTO horario_atividade (atividade_id, hora, vagas)
SELECT a.id, v.hora, v.vagas
FROM (VALUES
    ('Escavação de ovo de dino', TIME '09:00', 8),
    ('Escavação de ovo de dino', TIME '15:00', 8),
    ('Pintura rupestre',         TIME '10:30', 12),
    ('Pintura rupestre',         TIME '16:00', 12),
    ('Trilha dos mamutes',       TIME '08:00', 10),
    ('Arco e flecha',            TIME '11:00', 6),
    ('Arco e flecha',            TIME '14:30', 6),
    ('Fogueira & histórias',     TIME '20:00', 30),
    ('Banho de lama',            TIME '17:00', 6),
    ('Mini-caçadores',           TIME '09:30', 8),
    ('Mini-caçadores',           TIME '14:00', 8)
) AS v(nome, hora, vagas)
JOIN atividade a ON a.nome = v.nome;
