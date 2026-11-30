CREATE TABLE alarming_events
(
    id                  UUID                     NOT NULL,
    version             INTEGER                  NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    stream_id           VARCHAR(255)             NOT NULL,
    telemetry_timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    analytics_type      VARCHAR(255)             NOT NULL,
    event_type          VARCHAR(255)             NOT NULL,
    event_data          TEXT                     NOT NULL,
    thumbnail           VARCHAR(255)             NOT NULL,
    image               VARCHAR(255)             NOT NULL,
    video               VARCHAR(255)             NOT NULL,
    is_ignored          BOOLEAN                  NOT NULL,
    is_favourite        BOOLEAN                  NOT NULL,
    is_resolved         BOOLEAN                  NOT NULL,
    CONSTRAINT pk_alarming_events PRIMARY KEY (id)
);