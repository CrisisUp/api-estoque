-- ============================================================
-- Correção de saldo (apenas profile dev)
-- Adiciona as ENTRADAS INICIAIS que faltaram na V3 para que o
-- saldo de cada produto seja EXATAMENTE igual ao estoque atual,
-- mantendo o livro-razão íntegro (estoque = entradas - saídas).
-- ============================================================

-- Teclado TEC-001: estoque 25 = entrada 20 + 10 - venda 5
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000013', p.id, 'ENTRY', 10, 'Compra - reposição de estoque', NOW() - INTERVAL '85 days'
FROM products p WHERE p.sku = 'TEC-001'
ON CONFLICT (id) DO NOTHING;

-- SSD-004: estoque 30 = entrada 25 + 5
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000014', p.id, 'ENTRY', 5, 'Compra - lote adicional', NOW() - INTERVAL '50 days'
FROM products p WHERE p.sku = 'SSD-004'
ON CONFLICT (id) DO NOTHING;

-- RAM-005: estoque 14 = entrada 22 - venda 8
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000015', p.id, 'ENTRY', 22, 'Compra inicial', NOW() - INTERVAL '55 days'
FROM products p WHERE p.sku = 'RAM-005'
ON CONFLICT (id) DO NOTHING;

-- FON-006: estoque 1 = entrada 3 - venda 2 (estoque baixo p/ demo)
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000016', p.id, 'ENTRY', 3, 'Compra inicial', NOW() - INTERVAL '45 days'
FROM products p WHERE p.sku = 'FON-006'
ON CONFLICT (id) DO NOTHING;

-- WEB-009: estoque 3 = entrada 4 - venda 1 (estoque baixo p/ demo)
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000017', p.id, 'ENTRY', 4, 'Compra inicial', NOW() - INTERVAL '25 days'
FROM products p WHERE p.sku = 'WEB-009'
ON CONFLICT (id) DO NOTHING;

-- MON-003: estoque 8 = entrada 8 (venda 2 já registrada mantém saldo 6? não:
-- estoque declarado é 8, então venda 2 precisa ser compensada com entrada 2)
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000018', p.id, 'ENTRY', 2, 'Ajuste - correção de inventário', NOW() - INTERVAL '65 days'
FROM products p WHERE p.sku = 'MON-003'
ON CONFLICT (id) DO NOTHING;

-- Ajuste final de garantia: recalcula quantity como saldo das movimentações.
-- Em teoria já deve bater; serve de rede de segurança caso haja desvio.
UPDATE products p
SET quantity = COALESCE((
        SELECT SUM(CASE WHEN m.type = 'ENTRY' THEN m.quantity ELSE -m.quantity END)
        FROM movements m WHERE m.product_id = p.id
    ), 0),
    updated_at = NOW();
