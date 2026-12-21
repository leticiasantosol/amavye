CREATE TABLE family_link_audits (
                                    id UUID PRIMARY KEY,
                                    family_link_id UUID NOT NULL,
                                    actor_id UUID NOT NULL,
                                    action VARCHAR(30) NOT NULL,
                                    previous_status VARCHAR(20),
                                    new_status VARCHAR(20),
                                    previous_permission VARCHAR(30),
                                    new_permission VARCHAR(30),
                                    created_at TIMESTAMP NOT NULL,

                                    CONSTRAINT fk_family_link_audits_link
                                        FOREIGN KEY (family_link_id)
                                            REFERENCES family_links(id),

                                    CONSTRAINT fk_family_link_audits_actor
                                        FOREIGN KEY (actor_id)
                                            REFERENCES users(id)
);

CREATE INDEX idx_family_link_audits_link
    ON family_link_audits(family_link_id);

CREATE INDEX idx_family_link_audits_actor
    ON family_link_audits(actor_id);

CREATE INDEX idx_family_link_audits_created_at
    ON family_link_audits(created_at);