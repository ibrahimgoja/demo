CREATE TABLE audit_events (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type      VARCHAR(64)  NOT NULL,
    occurred_at     TIMESTAMPTZ  NOT NULL,
    actor_id        UUID,
    actor_username  VARCHAR(100),
    entity_id       UUID         NOT NULL,
    payload         JSONB
);

CREATE INDEX audit_events_occurred_at_idx ON audit_events (occurred_at DESC);
CREATE INDEX audit_events_event_type_idx ON audit_events (event_type);