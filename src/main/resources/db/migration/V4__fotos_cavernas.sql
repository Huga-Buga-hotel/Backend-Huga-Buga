-- =====================================================================
-- Huga Buga Hotel - fotos reais das cavernas
-- A V2 apontava as fotos para cdn.hugabuga.example, que não existe. Agora as 15 fotos ficam na própria API
-- (src/main/resources/static/fotos/cavernas/{slug}/{ordem}.jpg) e a URL é relativa à raiz do servidor,
-- como as fotos das avaliações. Fotos do Unsplash (licença livre): créditos em CREDITOS-FOTOS.md.
-- =====================================================================
UPDATE foto_caverna f
SET url     = '/fotos/cavernas/' || c.slug || '/' || f.ordem || '.jpg',
    legenda = v.legenda
FROM caverna c
JOIN (VALUES
    ('toca-do-mamute',          1, 'Vista pro vale'),
    ('toca-do-mamute',          2, 'Fogueira e sala'),
    ('toca-do-mamute',          3, 'Cantinho de descanso'),
    ('gruta-do-casal',          1, 'A cascata'),
    ('gruta-do-casal',          2, 'A gruta'),
    ('gruta-do-casal',          3, 'Banheira de pedra'),
    ('covil-dos-cacadores',     1, 'Fogueira da turma'),
    ('covil-dos-cacadores',     2, 'Noite na fogueira'),
    ('covil-dos-cacadores',     3, 'Camas coletivas'),
    ('suite-do-chefe-da-tribo', 1, 'Vista do topo'),
    ('suite-do-chefe-da-tribo', 2, 'Sala da suíte'),
    ('suite-do-chefe-da-tribo', 3, 'Lareira de pedra'),
    ('ninho-do-pterodactilo',   1, 'Vista do penhasco'),
    ('ninho-do-pterodactilo',   2, 'Rede sobre o vale'),
    ('ninho-do-pterodactilo',   3, 'Céu pela claraboia')
) AS v(slug, ordem, legenda) ON v.slug = c.slug
WHERE f.caverna_id = c.id AND f.ordem = v.ordem;
