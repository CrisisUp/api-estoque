-- ============================================================
-- Seed de dados de demonstração (apenas profile dev)
-- Popula categorias, fornecedores, produtos e movimentações.
-- Idempotente: usa ON CONFLICT / DO UPDATE para não duplicar.
-- ============================================================

-- ------------------------------------------------------------
-- CATEGORIAS
-- ------------------------------------------------------------
INSERT INTO categories (id, name, description, created_at, updated_at)
SELECT '10000000-0000-0000-0000-000000000001', 'Periféricos', 'Teclados, mouses, monitores e itens de entrada', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = '10000000-0000-0000-0000-000000000001');

INSERT INTO categories (id, name, description, created_at, updated_at)
SELECT '10000000-0000-0000-0000-000000000002', 'Hardware', 'Componentes internos, memória e armazenamento', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = '10000000-0000-0000-0000-000000000002');

INSERT INTO categories (id, name, description, created_at, updated_at)
SELECT '10000000-0000-0000-0000-000000000003', 'Áudio', 'Fones, caixas de som e equipamentos de áudio', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = '10000000-0000-0000-0000-000000000003');

INSERT INTO categories (id, name, description, created_at, updated_at)
SELECT '10000000-0000-0000-0000-000000000004', 'Acessórios', 'Cabos, adaptadores e itens diversos', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE id = '10000000-0000-0000-0000-000000000004');

-- ------------------------------------------------------------
-- FORNECEDORES (CNPJs válidos com dígitos verificadores)
-- ------------------------------------------------------------
INSERT INTO suppliers (id, name, cnpj, contact, email, phone, created_at, updated_at)
SELECT '20000000-0000-0000-0000-000000000001', 'Tech Supply', '11222333000181', 'Carlos Mendes', 'contato@techsupply.com.br', '(11) 4002-8922', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE id = '20000000-0000-0000-0000-000000000001');

INSERT INTO suppliers (id, name, cnpj, contact, email, phone, created_at, updated_at)
SELECT '20000000-0000-0000-0000-000000000002', 'Hardware Brasil', '99888777000155', 'Ana Souza', 'vendas@hardwarebrasil.com.br', '(11) 4002-8933', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE id = '20000000-0000-0000-0000-000000000002');

INSERT INTO suppliers (id, name, cnpj, contact, email, phone, created_at, updated_at)
SELECT '20000000-0000-0000-0000-000000000003', 'AudioPro Distribuidora', '12345678000195', 'Rafael Lima', 'comercial@audiopro.com.br', '(21) 4002-8944', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE id = '20000000-0000-0000-0000-000000000003');

INSERT INTO suppliers (id, name, cnpj, contact, email, phone, created_at, updated_at)
SELECT '20000000-0000-0000-0000-000000000004', 'Acessórios Prime', '45678901000175', 'Juliana Costa', 'pedidos@acessoriosprime.com.br', '(31) 4002-8955', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE id = '20000000-0000-0000-0000-000000000004');

-- ------------------------------------------------------------
-- PRODUTOS
-- TEC-001 já existe no banco (dado antigo de teste): normaliza via
-- ON CONFLICT (sku) DO UPDATE. Os demais são inseridos com UUID fixo.
-- ------------------------------------------------------------
INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000001', 'Teclado Mecânico RK61', 'Teclado mecânico compacto 60% com switches red e Bluetooth', 'TEC-001', 199.90, 25,
       c.id, s.id, 0, NOW() - INTERVAL '90 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Periféricos' AND s.name = 'Tech Supply'
ON CONFLICT (sku) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    price = EXCLUDED.price,
    quantity = EXCLUDED.quantity,
    category_id = EXCLUDED.category_id,
    supplier_id = EXCLUDED.supplier_id;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000002', 'Mouse Gamer G502', 'Mouse gamer com sensor HERO 25K e 11 botões programáveis', 'MOU-002', 299.90, 15,
       c.id, s.id, 0, NOW() - INTERVAL '80 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Periféricos' AND s.name = 'Tech Supply'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000003', 'Monitor 24" UltraGear', 'Monitor Full HD 144Hz com painel IPS 1ms', 'MON-003', 899.00, 8,
       c.id, s.id, 0, NOW() - INTERVAL '70 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Periféricos' AND s.name = 'Hardware Brasil'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000004', 'SSD NVMe 1TB', 'SSD NVMe PCIe 4.0 com leitura de até 7000MB/s', 'SSD-004', 549.00, 30,
       c.id, s.id, 0, NOW() - INTERVAL '60 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Hardware' AND s.name = 'Hardware Brasil'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000005', 'Memória RAM 16GB DDR5', 'Memória 16GB DDR5 5600MHz com dissipador', 'RAM-005', 429.00, 14,
       c.id, s.id, 0, NOW() - INTERVAL '55 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Hardware' AND s.name = 'Hardware Brasil'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000006', 'Fone Bluetooth JBL Tune', 'Fone over-ear Bluetooth com 40h de bateria', 'FON-006', 249.00, 1,
       c.id, s.id, 0, NOW() - INTERVAL '45 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Áudio' AND s.name = 'AudioPro Distribuidora'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000007', 'Caixa de Som JBL Flip 6', 'Caixa portátil Bluetooth à prova d''água', 'CAI-007', 699.00, 10,
       c.id, s.id, 0, NOW() - INTERVAL '40 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Áudio' AND s.name = 'AudioPro Distribuidora'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000008', 'Cabo USB-C 2m', 'Cabo USB-C para dados e carga rápida 60W', 'CAB-008', 39.90, 80,
       c.id, s.id, 0, NOW() - INTERVAL '30 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Acessórios' AND s.name = 'Acessórios Prime'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000009', 'Webcam Logitech C920', 'Webcam Full HD 1080p com microfones duplos', 'WEB-009', 449.00, 3,
       c.id, s.id, 0, NOW() - INTERVAL '25 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Acessórios' AND s.name = 'Acessórios Prime'
ON CONFLICT (id) DO NOTHING;

INSERT INTO products (id, name, description, sku, price, quantity, category_id, supplier_id, version, created_at, updated_at)
SELECT '30000000-0000-0000-0000-000000000010', 'Hub USB 4 portas', 'Hub USB 3.0 com 4 portas e leitura de cartão SD', 'HUB-010', 79.90, 15,
       c.id, s.id, 0, NOW() - INTERVAL '20 days', NOW()
FROM categories c, suppliers s
WHERE c.name = 'Acessórios' AND s.name = 'Acessórios Prime'
ON CONFLICT (id) DO NOTHING;

-- ------------------------------------------------------------
-- MOVIMENTAÇÕES (trilha de auditoria para o dashboard)
-- Referências por subquery (sku) para funcionar com o TEC-001
-- cujo id é o registro antigo.
-- ------------------------------------------------------------
-- Entradas de compra
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000001', p.id, 'ENTRY', 20, 'Compra inicial', NOW() - INTERVAL '90 days'
FROM products p WHERE p.sku = 'TEC-001'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000002', p.id, 'ENTRY', 15, 'Compra - reposição', NOW() - INTERVAL '75 days'
FROM products p WHERE p.sku = 'MOU-002'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000003', p.id, 'ENTRY', 25, 'Compra - lote SSD', NOW() - INTERVAL '55 days'
FROM products p WHERE p.sku = 'SSD-004'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000004', p.id, 'ENTRY', 10, 'Compra - teste de áudio', NOW() - INTERVAL '35 days'
FROM products p WHERE p.sku = 'CAI-007'
ON CONFLICT (id) DO NOTHING;

-- Entrada inicial MON-003 (monitor) e HUB-010 (hub) para trilha completa
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000011', p.id, 'ENTRY', 8, 'Compra inicial', NOW() - INTERVAL '70 days'
FROM products p WHERE p.sku = 'MON-003'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000012', p.id, 'ENTRY', 15, 'Compra inicial', NOW() - INTERVAL '20 days'
FROM products p WHERE p.sku = 'HUB-010'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000005', p.id, 'ENTRY', 80, 'Compra - cabos em grande quantidade', NOW() - INTERVAL '25 days'
FROM products p WHERE p.sku = 'CAB-008'
ON CONFLICT (id) DO NOTHING;

-- Saídas (vendas)
INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000006', p.id, 'EXIT', 5, 'Venda - pedido online', NOW() - INTERVAL '60 days'
FROM products p WHERE p.sku = 'TEC-001'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000007', p.id, 'EXIT', 2, 'Venda - loja física', NOW() - INTERVAL '40 days'
FROM products p WHERE p.sku = 'MON-003'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000008', p.id, 'EXIT', 8, 'Venda - combo gamer', NOW() - INTERVAL '30 days'
FROM products p WHERE p.sku = 'RAM-005'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000009', p.id, 'EXIT', 2, 'Venda - promoção de áudio', NOW() - INTERVAL '10 days'
FROM products p WHERE p.sku = 'FON-006'
ON CONFLICT (id) DO NOTHING;

INSERT INTO movements (id, product_id, type, quantity, reason, created_at)
SELECT '40000000-0000-0000-0000-000000000010', p.id, 'EXIT', 1, 'Venda - cliente corporativo', NOW() - INTERVAL '5 days'
FROM products p WHERE p.sku = 'WEB-009'
ON CONFLICT (id) DO NOTHING;
