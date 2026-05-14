CREATE TABLE weighing_session (
    id UUID PRIMARY KEY,
    transaction_id UUID REFERENCES transport_transaction(id),
    scale_id VARCHAR(50) NOT NULL REFERENCES scale(id),
    license_plate VARCHAR(10) NOT NULL,
    gross_weight_kg NUMERIC(10,3) NOT NULL,
    tare_kg NUMERIC(10,3) NOT NULL,
    net_weight_kg NUMERIC(10,3) NOT NULL,
    purchase_price NUMERIC(12,2) NOT NULL,
    profit_margin_pct NUMERIC(5,2) NOT NULL,
    sale_price NUMERIC(12,2) NOT NULL,
    total_cost NUMERIC(14,2) NOT NULL,
    total_revenue NUMERIC(14,2) NOT NULL,
    weighed_at TIMESTAMP NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL UNIQUE
);
