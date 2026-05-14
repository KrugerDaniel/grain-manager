CREATE TABLE branch (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE grain (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    purchase_price NUMERIC(12,2) NOT NULL,
    stock_kg NUMERIC(14,3) NOT NULL,
    stock_max_kg NUMERIC(14,3) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE truck (
    id UUID PRIMARY KEY,
    license_plate VARCHAR(10) NOT NULL UNIQUE,
    tare_kg NUMERIC(10,3) NOT NULL,
    branch_id UUID NOT NULL REFERENCES branch(id),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE scale (
    id VARCHAR(50) PRIMARY KEY,
    branch_id UUID NOT NULL REFERENCES branch(id),
    api_key_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE transport_transaction (
    id UUID PRIMARY KEY,
    truck_id UUID NOT NULL REFERENCES truck(id),
    grain_id UUID NOT NULL REFERENCES grain(id),
    branch_id UUID NOT NULL REFERENCES branch(id),
    status VARCHAR(20) NOT NULL,
    dispatched_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
