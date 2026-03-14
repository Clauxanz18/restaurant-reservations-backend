-- Seed roles
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_MANAGER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_STAFF') ON CONFLICT (name) DO NOTHING;

-- Seed admin user (password: admin123)
INSERT INTO users (username, email, password, full_name, enabled, created_on)
SELECT 'admin', 'admin@reservations.com',
       '$2a$10$jAYCm2gm4Uwb9r09WqG3eOHs/6GX5KIcsBR6GCaewGuSkqwum3CAW',
       'System Admin', true, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = u.id AND role_id = r.id);
