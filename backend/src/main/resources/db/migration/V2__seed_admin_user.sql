-- password123 bcrypt hash
INSERT INTO admin_user (email, password_hash)
VALUES ('admin@demo.com', '$2a$10$B6YNIyS9qz0AXI3JtWTQb.4kuAk2NCcDBKu8nJ89qkb9eTCdEwZau')
ON CONFLICT DO NOTHING;
