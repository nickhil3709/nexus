CREATE TABLE source_system (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code       VARCHAR(50)  NOT NULL UNIQUE,
    name       VARCHAR(100) NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

INSERT INTO source_system (code, name)
VALUES ('INTERNET_BANKING', 'Internet Banking'),
       ('MOBILE_BANKING', 'Mobile Banking');
