# ADR 0013: Two-state columns become a boolean named active

Status: Accepted
Date: 2026-12-14

## Context

Several tables had a status with only two values, ACTIVE and INACTIVE.

## Decision

Use `active` (boolean, NOT NULL, default true) on account, student, teacher, subject, theme and room. Tables with real lifecycles keep a status text.

## Alternatives considered

- Status text: flexible but easy to mistype.
- A nullable `deactivated_at`: also tells since when, not chosen.
- Column name `is_active`: rejected, it makes Java getters confusing.

## Consequences

- Simpler code and queries.
- A third state later needs a migration to a status column.
- Whether weekly_availability needs the flag is OPEN.
