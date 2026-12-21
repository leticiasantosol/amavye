CREATE TABLE family_invites (
                                id UUID PRIMARY KEY,
                                owner_id UUID NOT NULL,
                                code_hash VARCHAR(255) NOT NULL UNIQUE,
                                created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                expires_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                used_at TIMESTAMP WITHOUT TIME ZONE,
                                active BOOLEAN NOT NULL DEFAULT TRUE,

                                CONSTRAINT fk_family_invite_owner
                                    FOREIGN KEY (owner_id) REFERENCES users(id),

                                CONSTRAINT chk_family_invite_expiration
                                    CHECK (expires_at > created_at)
);

CREATE INDEX idx_family_invites_owner
    ON family_invites(owner_id);

CREATE INDEX idx_family_invites_active
    ON family_invites(active);
