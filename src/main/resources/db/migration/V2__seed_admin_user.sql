-- Seed: usuário admin padrão (apenas para desenvolvimento)
-- Gere o hash BCrypt da senha desejada com:
--   python3 -c "import bcrypt; print(bcrypt.hashpw(b'admin', bcrypt.gensalt()).decode())"
-- Ou use https://bcrypt-generator.com com rounds=10

-- Hash gerado para 'admin' com rounds=10:
INSERT INTO users (id, username, password, role, enabled, created_at)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'admin',
    '$2a$10$O67gyCrqxpWriDzgKTQIf.29WHzB0wV3tgxR/qS9Wwf2Ir0t8YQHy',
    'ADMIN',
    TRUE,
    NOW()
) ON CONFLICT (username) DO NOTHING;
