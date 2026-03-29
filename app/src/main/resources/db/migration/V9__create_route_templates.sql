CREATE TABLE route_templates (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_type_id BIGINT NOT NULL REFERENCES application_types(id),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_route_templates_application_type UNIQUE (application_type_id)
);

CREATE TABLE route_template_steps (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    route_template_id    BIGINT NOT NULL REFERENCES route_templates(id),
    step_order           INT NOT NULL DEFAULT 0,
    step_type            VARCHAR(50) NOT NULL,
    approval_type        VARCHAR(50) NOT NULL,
    assignee_user_id     BIGINT,
    assignee_position_id BIGINT,
    condition            JSONB,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_route_template_steps_template_order
    ON route_template_steps (route_template_id, step_order);

ALTER TABLE route_template_steps
    ADD CONSTRAINT chk_step_type CHECK (
        step_type IN ('SPECIFIC_USER', 'APPLICANT_MANAGER', 'DEPARTMENT_MANAGER',
                      'UPPER_DEPARTMENT_MANAGER', 'SPECIFIC_ROLE')
    );

ALTER TABLE route_template_steps
    ADD CONSTRAINT chk_approval_type CHECK (
        approval_type IN ('APPROVE', 'CIRCULATION')
    );

ALTER TABLE route_template_steps
    ADD CONSTRAINT chk_specific_user_requires_assignee CHECK (
        step_type != 'SPECIFIC_USER' OR assignee_user_id IS NOT NULL
    );

ALTER TABLE route_template_steps
    ADD CONSTRAINT chk_specific_role_requires_position CHECK (
        step_type != 'SPECIFIC_ROLE' OR assignee_position_id IS NOT NULL
    );
