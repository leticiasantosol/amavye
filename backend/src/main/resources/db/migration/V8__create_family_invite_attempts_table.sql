CREATE TABLE family_invite_attempts (
                                        id UUID PRIMARY KEY,
                                        user_id UUID NOT NULL UNIQUE,
                                        failed_attempts INTEGER NOT NULL DEFAULT 0,
                                        window_started_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                                        blocked_until TIMESTAMP WITHOUT TIME ZONE,
                                        updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

                                        CONSTRAINT fk_family_invite_attempt_user
                                            FOREIGN KEY (user_id) REFERENCES users(id),

                                        CONSTRAINT chk_family_invite_failed_attempts
                                            CHECK (failed_attempts >= 0)
);

CREATE INDEX idx_family_invite_attempts_blocked_until
    ON family_invite_attempts(blocked_until);
