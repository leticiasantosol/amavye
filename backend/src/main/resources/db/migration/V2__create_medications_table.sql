CREATE TABLE medications (
                             id UUID PRIMARY KEY,
                             owner_id UUID NOT NULL,
                             name VARCHAR(150) NOT NULL,
                             presentation VARCHAR(50),
                             dosage VARCHAR(100),
                             notes TEXT,
                             active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_by UUID NOT NULL,
                             created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

                             CONSTRAINT fk_medications_owner
                                 FOREIGN KEY (owner_id) REFERENCES users(id),

                             CONSTRAINT fk_medications_created_by
                                 FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE INDEX idx_medications_owner_id
    ON medications(owner_id);