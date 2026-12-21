CREATE TABLE medication_schedules (
                                      id UUID PRIMARY KEY,
                                      medication_id UUID NOT NULL,
                                      scheduled_time TIME NOT NULL,
                                      active BOOLEAN NOT NULL DEFAULT TRUE,
                                      created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

                                      CONSTRAINT fk_schedules_medication
                                          FOREIGN KEY (medication_id) REFERENCES medications(id)
);

CREATE INDEX idx_schedules_medication_id
    ON medication_schedules(medication_id);