CREATE TABLE user_accounts (
 id UUID PRIMARY KEY, email VARCHAR(254) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL,
 display_name VARCHAR(100) NOT NULL, role VARCHAR(30) NOT NULL, enabled BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT ck_user_role CHECK (role IN ('DEVELOPER','API_PROVIDER','ADMIN'))
);
CREATE UNIQUE INDEX uq_user_email_lower ON user_accounts (LOWER(email));

CREATE TABLE developer_profiles (
 id UUID PRIMARY KEY, user_id UUID NOT NULL UNIQUE REFERENCES user_accounts(id), organization VARCHAR(150), phone VARCHAR(40),
 website VARCHAR(500), onboarding_complete BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE published_apis (
 id UUID PRIMARY KEY, slug VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(150) NOT NULL, description VARCHAR(2000) NOT NULL,
 base_url VARCHAR(500) NOT NULL, documentation_url VARCHAR(500), status VARCHAR(30) NOT NULL,
 owner_id UUID NOT NULL REFERENCES user_accounts(id), review_comment VARCHAR(500),
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT ck_api_status CHECK (status IN ('DRAFT','PENDING_APPROVAL','PUBLISHED','DEPRECATED','RETIRED','REJECTED'))
);
CREATE INDEX idx_api_catalog ON published_apis(status,name);
CREATE INDEX idx_api_owner ON published_apis(owner_id);

CREATE TABLE api_tags (api_id UUID NOT NULL REFERENCES published_apis(id) ON DELETE CASCADE, tag VARCHAR(50) NOT NULL, PRIMARY KEY(api_id,tag));
CREATE INDEX idx_api_tag_lower ON api_tags(LOWER(tag));

CREATE TABLE api_versions (
 id UUID PRIMARY KEY, api_id UUID NOT NULL REFERENCES published_apis(id) ON DELETE CASCADE, version_name VARCHAR(40) NOT NULL,
 endpoint_url VARCHAR(500) NOT NULL, changelog TEXT, deprecated_at TIMESTAMPTZ, retired_at TIMESTAMPTZ,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 UNIQUE(api_id,version_name)
);

CREATE TABLE api_keys (
 id UUID PRIMARY KEY, developer_id UUID NOT NULL REFERENCES user_accounts(id), name VARCHAR(100) NOT NULL,
 key_prefix VARCHAR(20) NOT NULL UNIQUE, key_hash VARCHAR(64) NOT NULL UNIQUE, active BOOLEAN NOT NULL DEFAULT TRUE,
 last_used_at TIMESTAMPTZ, expires_at TIMESTAMPTZ, revoked_at TIMESTAMPTZ,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_api_key_developer ON api_keys(developer_id,created_at DESC);
CREATE INDEX idx_api_key_lookup ON api_keys(key_hash) WHERE active=TRUE;

CREATE TABLE audit_logs (
 id UUID PRIMARY KEY, actor_id UUID, action VARCHAR(80) NOT NULL, entity_type VARCHAR(80) NOT NULL, entity_id UUID, details TEXT,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_audit_actor_time ON audit_logs(actor_id,created_at DESC);
