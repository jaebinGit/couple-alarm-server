# Flyway Migration Guide

- Production profile enables Flyway with `baseline-on-migrate=true` and `baseline-version=1`.
- Existing production schema is baselined at version `1` on first startup.
- Current migration for couple unique-index fix: `V2__drop_unique_constraints_on_couples_users.sql`.
- New schema changes must be added as `V3__*.sql`, `V4__*.sql`, ...

## How To Add A Migration

1. Copy `V3__bugfix_template.sql.example` to the next versioned SQL file.
2. Write forward-only SQL (no destructive rollback assumptions).
3. Deploy app and let Flyway run migration automatically.
