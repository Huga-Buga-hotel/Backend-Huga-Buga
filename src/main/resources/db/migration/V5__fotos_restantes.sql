-- =====================================================================
-- Huga Buga Hotel - fotos das atividades e fotos 4 e 5 de cada caverna
-- A galeria do site tem 5 quadros. Arquivos em src/main/resources/static/fotos (créditos em CREDITOS-FOTOS.md).
-- =====================================================================
ALTER TABLE atividade ADD COLUMN foto_url varchar(255);

UPDATE atividade a
SET foto_url = '/fotos/atividades/' || v.arquivo || '.jpg'
FROM (VALUES
    ('Escavação de ovo de dino', 'escavacao-de-ovo-de-dino'),
    ('Pintura rupestre',         'pintura-rupestre'),
    ('Trilha dos mamutes',       'trilha-dos-mamutes'),
    ('Arco e flecha',            'arco-e-flecha'),
    ('Fogueira & histórias',     'fogueira-e-historias'),
    ('Banho de lama',            'banho-de-lama'),
    ('Mini-caçadores',           'mini-cacadores')
) AS v(nome, arquivo)
WHERE a.nome = v.nome;

INSERT INTO foto_caverna (caverna_id, url, legenda, ordem)
SELECT c.id, '/fotos/cavernas/' || c.slug || '/' || v.ordem || '.jpg', v.legenda, v.ordem
FROM (VALUES
    ('toca-do-mamute',          4, 'Rede de descanso'),
    ('toca-do-mamute',          5, 'Berço dos pequenos'),
    ('gruta-do-casal',          4, 'Banho a dois'),
    ('gruta-do-casal',          5, 'O vale'),
    ('covil-dos-cacadores',     4, 'Redes da turma'),
    ('covil-dos-cacadores',     5, 'Fogo alto'),
    ('suite-do-chefe-da-tribo', 4, 'Banheira do chefe'),
    ('suite-do-chefe-da-tribo', 5, 'Varanda sobre o vale'),
    ('ninho-do-pterodactilo',   4, 'Banheira'),
    ('ninho-do-pterodactilo',   5, 'Mirante')
) AS v(slug, ordem, legenda)
JOIN caverna c ON c.slug = v.slug;
