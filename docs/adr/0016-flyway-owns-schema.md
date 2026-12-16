# ADR 0016: Flyway owns the schema, Hibernate only validates

Status: Proposed
Date: 2026-12-14

## Context

Hibernate's own schema tool cannot create partial indexes, CHECK constraints or exclusion constraints, which this design depends on.

## Decision

Flyway migrations create and change all tables. Hibernate runs with `ddl-auto=validate`. Ids use `GenerationType.IDENTITY`. `TIMESTAMPTZ` maps to `Instant`, `TIME` to `LocalTime`, `DATE` to `LocalDate`. Enums use `EnumType.STRING`. `open-in-view` is off. Audit_log and stripe_event entities are immutable.

## Alternatives considered

- Hibernate `update` or `create`: rejected, it cannot express the constraints.

## Consequences

- Names in Java enums must match database strings exactly.
- `created_at` and `updated_at` are filled by Hibernate or Spring auditing.
- `currency` should be `varchar(3)`, because `char(3)` can fail validation.
- Not yet confirmed by the team.
