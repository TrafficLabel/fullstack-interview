CREATE TABLE admin_user (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE affiliate (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE link (
    id SERIAL PRIMARY KEY,
    affiliate_id INTEGER NOT NULL REFERENCES affiliate(id),
    name VARCHAR(255) NOT NULL,
    key VARCHAR(8) UNIQUE NOT NULL,
    target_url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE click_event (
    id SERIAL PRIMARY KEY,
    link_id INTEGER NOT NULL REFERENCES link(id),
    clicked_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ip_address VARCHAR(45),
    user_agent VARCHAR(512),
    referrer VARCHAR(2048)
);

CREATE INDEX idx_click_event_link_id ON click_event(link_id);
CREATE INDEX idx_click_event_clicked_at ON click_event(clicked_at);
CREATE INDEX idx_link_key ON link(key);
