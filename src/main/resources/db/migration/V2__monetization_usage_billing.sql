CREATE TABLE subscription_plans (
 id UUID PRIMARY KEY, code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(80) NOT NULL,
 monthly_price NUMERIC(19,2) NOT NULL, included_requests BIGINT NOT NULL,
 overage_price_per_request NUMERIC(19,6) NOT NULL, rate_limit_per_minute INT NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE consumer_applications (
 id UUID PRIMARY KEY, developer_id UUID NOT NULL REFERENCES user_accounts(id), name VARCHAR(120) NOT NULL,
 description VARCHAR(500), callback_url VARCHAR(500), active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 UNIQUE(developer_id,name)
);
CREATE INDEX idx_app_developer ON consumer_applications(developer_id);

CREATE TABLE subscriptions (
 id UUID PRIMARY KEY, developer_id UUID NOT NULL REFERENCES user_accounts(id),
 application_id UUID NOT NULL REFERENCES consumer_applications(id), api_id UUID NOT NULL REFERENCES published_apis(id),
 plan_id UUID NOT NULL REFERENCES subscription_plans(id), status VARCHAR(20) NOT NULL,
 current_period_start DATE NOT NULL, current_period_end DATE NOT NULL, cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT ck_subscription_status CHECK(status IN ('ACTIVE','CANCELLED','SUSPENDED')),
 UNIQUE(application_id,api_id)
);
CREATE INDEX idx_subscription_developer ON subscriptions(developer_id,status);

CREATE TABLE usage_events (
 id UUID PRIMARY KEY, event_id UUID NOT NULL UNIQUE, subscription_id UUID NOT NULL REFERENCES subscriptions(id),
 api_id UUID NOT NULL REFERENCES published_apis(id), application_id UUID NOT NULL REFERENCES consumer_applications(id),
 request_count BIGINT NOT NULL, response_status INT NOT NULL, latency_ms BIGINT NOT NULL, occurred_at TIMESTAMPTZ NOT NULL,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_usage_subscription_period ON usage_events(subscription_id,occurred_at);
CREATE INDEX idx_usage_api_time ON usage_events(api_id,occurred_at);

CREATE TABLE invoices (
 id UUID PRIMARY KEY, developer_id UUID NOT NULL REFERENCES user_accounts(id), invoice_number VARCHAR(40) NOT NULL UNIQUE,
 period_start DATE NOT NULL, period_end DATE NOT NULL, status VARCHAR(20) NOT NULL,
 subtotal NUMERIC(19,2) NOT NULL, tax NUMERIC(19,2) NOT NULL, total NUMERIC(19,2) NOT NULL,
 due_date DATE NOT NULL, paid_at TIMESTAMPTZ,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT ck_invoice_status CHECK(status IN ('DRAFT','ISSUED','PAID','VOID')),
 UNIQUE(developer_id,period_start,period_end)
);

CREATE TABLE invoice_lines (
 id UUID PRIMARY KEY, invoice_id UUID NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
 subscription_id UUID NOT NULL REFERENCES subscriptions(id), description VARCHAR(255) NOT NULL,
 quantity BIGINT NOT NULL, unit_price NUMERIC(19,6) NOT NULL, amount NUMERIC(19,2) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_invoice_line_invoice ON invoice_lines(invoice_id);
