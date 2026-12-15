CREATE TABLE event_store (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    aggregate_id UUID NOT NULL,
    aggregate_type VARCHAR(80) NOT NULL,
    event_type VARCHAR(120) NOT NULL,
    event_version INTEGER NOT NULL,
    aggregate_version BIGINT NOT NULL,
    event_data TEXT NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_event_aggregate_version UNIQUE (aggregate_id, aggregate_version)
);
CREATE INDEX idx_event_store_aggregate ON event_store(aggregate_id, aggregate_version);

CREATE TABLE order_read_model (
    order_id UUID PRIMARY KEY,
    customer_id VARCHAR(100) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INTEGER NOT NULL,
    total_amount NUMERIC(14,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE order_snapshots (
    id BIGSERIAL PRIMARY KEY,
    aggregate_id UUID NOT NULL,
    aggregate_version BIGINT NOT NULL,
    snapshot_data TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_snapshot_aggregate_version UNIQUE (aggregate_id, aggregate_version)
);
CREATE INDEX idx_snapshot_aggregate ON order_snapshots(aggregate_id, aggregate_version DESC);
