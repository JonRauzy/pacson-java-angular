# ADR 0014: Timestamps only where users edit or the flow matters

Status: Accepted
Date: 2026-12-15

## Context

Not every table needs created_at and updated_at. The audit log records admin actions.

## Decision

Rows that customers or teachers edit, and flow tables (payment, refund, voucher, session, session_student, enrollment, theme_run), have timestamps. Admin-only tables (teacher, teacher_subject, subject, theme, room) have none, and their edits go to audit_log. The review has `created_at` only. See the table in `docs/database/schema.md`.

## Alternatives considered

- Timestamps on every table: simplest, but extra columns that carry no information.
- Audit log only: it does not see customer or teacher edits and relies on code remembering to write it.

## Consequences

- Two base classes in Java: both timestamps, or `created_at` only.
- audit_log must record every admin edit of the catalogue. The `details` column for old and new values is proposed [PENDING].
