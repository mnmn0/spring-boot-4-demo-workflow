CREATE TABLE form_field_definitions (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_type_id BIGINT NOT NULL REFERENCES application_types(id),
    field_order         INT NOT NULL DEFAULT 0,
    field_name          VARCHAR(255) NOT NULL,
    label               VARCHAR(255) NOT NULL,
    field_type          VARCHAR(50) NOT NULL,
    required            BOOLEAN NOT NULL DEFAULT FALSE,
    options             JSONB,
    used_for_condition  BOOLEAN NOT NULL DEFAULT FALSE,
    deleted             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_form_field_definitions_active_name
    ON form_field_definitions (application_type_id, field_name)
    WHERE deleted = FALSE;
