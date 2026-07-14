CREATE TABLE IF NOT EXISTS branches (
    id BIGSERIAL PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(30) NOT NULL,
    province_id BIGINT,
    district VARCHAR(100),
    address VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_branches_code UNIQUE (code),
    CONSTRAINT fk_branches_province FOREIGN KEY (province_id) REFERENCES provinces(id)
);

CREATE INDEX IF NOT EXISTS idx_branches_province_id ON branches(province_id);

ALTER TABLE agents ADD COLUMN IF NOT EXISTS branch_id BIGINT;
ALTER TABLE users ADD COLUMN IF NOT EXISTS managed_branch_id BIGINT;
CREATE INDEX IF NOT EXISTS idx_agents_branch_id ON agents(branch_id);
CREATE INDEX IF NOT EXISTS idx_users_managed_branch_id ON users(managed_branch_id);

ALTER TABLE agents
    ADD CONSTRAINT fk_agents_branch FOREIGN KEY (branch_id) REFERENCES branches(id);
ALTER TABLE users
    ADD CONSTRAINT fk_users_managed_branch FOREIGN KEY (managed_branch_id) REFERENCES branches(id);
