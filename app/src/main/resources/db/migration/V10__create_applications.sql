CREATE TABLE applications (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_type_id BIGINT NOT NULL REFERENCES application_types(id),
    applicant_id        BIGINT NOT NULL REFERENCES users(id),
    title               VARCHAR(255) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_applications_applicant ON applications (applicant_id);
CREATE INDEX idx_applications_status ON applications (status);

ALTER TABLE applications
    ADD CONSTRAINT chk_application_status CHECK (
        status IN ('DRAFT', 'IN_PROGRESS', 'APPROVED', 'REJECTED', 'SENT_BACK')
    );

CREATE TABLE application_form_values (
    id                       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id           BIGINT NOT NULL REFERENCES applications(id),
    form_field_definition_id BIGINT NOT NULL REFERENCES form_field_definitions(id),
    value                    TEXT,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_application_form_values UNIQUE (application_id, form_field_definition_id)
);

CREATE TABLE approval_routes (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id BIGINT NOT NULL UNIQUE REFERENCES applications(id),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE approval_steps (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    approval_route_id BIGINT NOT NULL REFERENCES approval_routes(id),
    step_order        INT NOT NULL,
    assignee_id       BIGINT NOT NULL REFERENCES users(id),
    approval_type     VARCHAR(20) NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_approval_steps_order UNIQUE (approval_route_id, step_order)
);

ALTER TABLE approval_steps
    ADD CONSTRAINT chk_approval_step_type CHECK (
        approval_type IN ('APPROVE', 'CIRCULATION')
    );

ALTER TABLE approval_steps
    ADD CONSTRAINT chk_approval_step_status CHECK (
        status IN ('WAITING', 'CURRENT', 'APPROVED', 'SENT_BACK', 'REJECTED', 'SKIPPED')
    );
