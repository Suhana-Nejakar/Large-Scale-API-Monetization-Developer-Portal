# Complete ER diagram

```mermaid
erDiagram
 USER_ACCOUNTS ||--|| DEVELOPER_PROFILES : has
 USER_ACCOUNTS ||--o{ PUBLISHED_APIS : owns
 USER_ACCOUNTS ||--o{ API_KEYS : creates
 PUBLISHED_APIS ||--o{ API_VERSIONS : versions
 PUBLISHED_APIS ||--o{ API_TAGS : tagged
 USER_ACCOUNTS ||--o{ AUDIT_LOGS : performs
 USER_ACCOUNTS ||--o{ CONSUMER_APPLICATIONS : owns
 USER_ACCOUNTS ||--o{ SUBSCRIPTIONS : purchases
 USER_ACCOUNTS ||--o{ INVOICES : billed
 CONSUMER_APPLICATIONS ||--o{ SUBSCRIPTIONS : subscribes
 PUBLISHED_APIS ||--o{ SUBSCRIPTIONS : monetized_by
 SUBSCRIPTION_PLANS ||--o{ SUBSCRIPTIONS : selected
 SUBSCRIPTIONS ||--o{ USAGE_EVENTS : meters
 PUBLISHED_APIS ||--o{ USAGE_EVENTS : receives
 CONSUMER_APPLICATIONS ||--o{ USAGE_EVENTS : generates
 INVOICES ||--o{ INVOICE_LINES : contains
 SUBSCRIPTIONS ||--o{ INVOICE_LINES : charged_for
```

Redis holds short-lived per-subscription rate counters; PostgreSQL remains the billing system of record. Kafka usage events are idempotently persisted using `usage_events.event_id`.
