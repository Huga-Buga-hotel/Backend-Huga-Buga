-- =====================================================================
-- Huga Buga Hotel - dado de DEMONSTRAÇÃO (apresentação / vídeo)
-- Cria para a Marina (marina.souza@example.com) uma estadia JÁ CONCLUÍDA na Toca do Mamute,
-- paga com cartão, para mostrar "Passadas" em Minhas reservas e o botão "Avaliar estadia".
-- (Uma estadia concluída não dá para criar pela interface: o check-in nunca pode ser no passado.)
--
-- Uso, com o banco do docker compose no ar:
--   docker compose exec -T db psql -U hugabuga -d hugabuga < scripts/demo/estadia-concluida.sql
--
-- Pode rodar mais de uma vez: a reserva HB-DEMO só é criada se ainda não existir.
-- NÃO rode em produção.
-- =====================================================================
WITH nova AS (
    INSERT INTO reserva (codigo, usuario_id, caverna_id, unidade_id, check_in, check_out, adultos, criancas,
                         status, expira_em, responsavel_nome, responsavel_email, responsavel_celular,
                         responsavel_pais, responsavel_tipo_documento, responsavel_documento,
                         valor_diarias, total, criado_em, atualizado_em)
    SELECT 'HB-DEMO', u.id, c.id, uc.id, current_date - 15, current_date - 12, 2, 1,
           'CONCLUIDA', now() - interval '20 days', 'Marina Souza', u.email, u.celular,
           'BR', 'CPF', u.numero_documento,
           c.preco_base_centavos * 3, c.preco_base_centavos * 3, now() - interval '20 days', now() - interval '11 days'
    FROM usuario u
    JOIN caverna c ON c.slug = 'toca-do-mamute'
    JOIN unidade_caverna uc ON uc.caverna_id = c.id AND uc.codigo = 'T-01'
    WHERE u.email = 'marina.souza@example.com'
      AND NOT EXISTS (SELECT 1 FROM reserva WHERE codigo = 'HB-DEMO')
    RETURNING id, total, criado_em
), hospedes AS (
    INSERT INTO hospede_reserva (reserva_id, nome, tipo, idade)
    SELECT nova.id, h.nome, h.tipo, h.idade
    FROM nova
    CROSS JOIN (VALUES ('Marina Souza', 'ADULTO', NULL::int), ('Rafael', 'ADULTO', NULL), ('Theo', 'CRIANCA', 9))
        AS h(nome, tipo, idade)
    RETURNING 1
)
INSERT INTO pagamento (reserva_id, metodo, status, valor_centavos, parcelas, cartao_final, cartao_bandeira,
                       criado_em, aprovado_em)
SELECT id, 'CARTAO', 'APROVADO', total, 3, '1111', 'VISA', criado_em, criado_em
FROM nova;

SELECT codigo, status, check_in, check_out, total FROM reserva WHERE codigo = 'HB-DEMO';
