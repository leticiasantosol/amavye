CREATE TABLE family_links (
                              id UUID PRIMARY KEY,
                              owner_id UUID NOT NULL,
                              family_member_id UUID NOT NULL,
                              permission VARCHAR(30),
                              status VARCHAR(20) NOT NULL,
                              created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                              updated_at TIMESTAMP WITHOUT TIME ZONE,
                              revoked_at TIMESTAMP WITHOUT TIME ZONE,

                              CONSTRAINT fk_family_link_owner
                                  FOREIGN KEY (owner_id) REFERENCES users(id),

                              CONSTRAINT fk_family_link_member
                                  FOREIGN KEY (family_member_id) REFERENCES users(id),

                              CONSTRAINT chk_family_link_status
                                  CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED', 'REVOKED')),

                              CONSTRAINT chk_family_link_permission
                                  CHECK (
                                      permission IS NULL
                                          OR permission IN ('VIEW_ONLY', 'ORGANIZATION_SUPPORT')
                                      ),

                              CONSTRAINT chk_family_link_different_users
                                  CHECK (owner_id <> family_member_id)
);

CREATE INDEX idx_family_links_owner
    ON family_links(owner_id);

CREATE INDEX idx_family_links_member
    ON family_links(family_member_id);

CREATE INDEX idx_family_links_status
    ON family_links(status);
