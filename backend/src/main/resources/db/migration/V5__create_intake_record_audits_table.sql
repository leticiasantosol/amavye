CREATE TABLE intake_record_audits (
                                      id UUID PRIMARY KEY,
                                      intake_record_id UUID NOT NULL,
                                      previous_status VARCHAR(20) NOT NULL,
                                      new_status VARCHAR(20) NOT NULL,
                                      previous_recorded_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                      new_recorded_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                      changed_by UUID NOT NULL,
                                      changed_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

                                      CONSTRAINT fk_audit_intake_record
                                          FOREIGN KEY (intake_record_id)
                                              REFERENCES intake_records(id),

                                      CONSTRAINT fk_audit_changed_by
                                          FOREIGN KEY (changed_by)
                                              REFERENCES users(id)
);

CREATE INDEX idx_intake_audit_record
    ON intake_record_audits(intake_record_id);