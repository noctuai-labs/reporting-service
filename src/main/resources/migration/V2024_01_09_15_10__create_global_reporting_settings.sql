CREATE TABLE global_reporting_settings
(
    id                                 UUID                     NOT NULL,
    video_capture_padding_time_seconds INTEGER                  NOT NULL,
    data_retention_time_days           INTEGER                  NOT NULL,
    version                            INTEGER                  NOT NULL,
    created_at                         TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                         TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_global_reporting_settings PRIMARY KEY (id)
);

INSERT INTO global_reporting_settings
VALUES (gen_random_uuid(), 5, 7, 0, now(), now());