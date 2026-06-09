CREATE TABLE conversion_event (
    id SERIAL PRIMARY KEY,
    click_id INTEGER NOT NULL REFERENCES click_event(id),
    type VARCHAR(20) NOT NULL, -- REGISTRATION, DEPOSIT, WITHDRAWAL
    amount NUMERIC(12,2),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_conversion_event_click_id ON conversion_event(click_id);
CREATE INDEX idx_conversion_event_type ON conversion_event(type);
CREATE INDEX idx_conversion_event_created_at ON conversion_event(created_at);
