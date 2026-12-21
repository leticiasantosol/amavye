CREATE TABLE intake_records (
                                id UUID PRIMARY KEY,
                                medication_id UUID NOT NULL,
                                schedule_id UUID,
                                scheduled_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                recorded_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                recorded_by UUID NOT NULL,
                                status VARCHAR(20) NOT NULL,
                                created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                updated_at TIMESTAMP WITHOUT TIME ZONE,

                                CONSTRAINT fk_intake_medication
                                    FOREIGN KEY (medication_id) REFERENCES medications(id),

                                CONSTRAINT fk_intake_schedule
                                    FOREIGN KEY (schedule_id) REFERENCES medication_schedules(id),

                                CONSTRAINT fk_intake_recorded_by
                                    FOREIGN KEY (recorded_by) REFERENCES users(id),

                                CONSTRAINT chk_intake_status
                                    CHECK (status IN ('TAKEN', 'NOT_TAKEN'))
);

CREATE INDEX idx_intake_medication_id
    ON intake_records(medication_id);

CREATE INDEX idx_intake_scheduled_at
    ON intake_records(scheduled_at);

CREATE INDEX idx_intake_recorded_by
    ON intake_records(recorded_by);
